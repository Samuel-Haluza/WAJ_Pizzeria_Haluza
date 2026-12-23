package sk.ukf.pizzeria.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.pizza.PizzaCardDto;
import sk.ukf.pizzeria.dto.pizza.PizzaDetailDto;
import sk.ukf.pizzeria.dto.pizza.PizzaForm;
import sk.ukf.pizzeria.entity.Ingredient;
import sk.ukf.pizzeria.entity.Pizza;
import sk.ukf.pizzeria.entity.PizzaSize;
import sk.ukf.pizzeria.entity.Tag;
import sk.ukf.pizzeria.enums.PizzaSizeType;
import sk.ukf.pizzeria.exception.BusinessValidationException;
import sk.ukf.pizzeria.exception.ObjectNotFoundException;
import sk.ukf.pizzeria.repository.IngredientRepository;
import sk.ukf.pizzeria.repository.PizzaRepository;
import sk.ukf.pizzeria.repository.TagRepository;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PizzaService {
    private final PizzaRepository pizzaRepository;
    private final IngredientRepository ingredientRepository;
    private final TagRepository tagRepository;

    public PizzaService(PizzaRepository pizzaRepository, IngredientRepository ingredientRepository,
                        TagRepository tagRepository) {
        this.pizzaRepository = pizzaRepository;
        this.ingredientRepository = ingredientRepository;
        this.tagRepository = tagRepository;
    }

    // ---------------------------------------------------------------- verejná ponuka

    @Transactional(readOnly = true)
    public List<PizzaCardDto> findMenu(String name, Long tagId) {
        String search = name == null || name.isBlank() ? null : name.trim();
        return pizzaRepository.searchMenu(search, tagId)
                .stream().map(PizzaCardDto::from).toList();
    }

    // vyradená pizza sa v ponuke nezobrazí -> 404
    @Transactional(readOnly = true)
    public PizzaDetailDto findMenuDetail(String slug) {
        Pizza pizza = pizzaRepository.findBySlugAndDeletedAtIsNull(slug)
                .orElseThrow(() -> new ObjectNotFoundException("Pizza", slug));
        return PizzaDetailDto.from(pizza);
    }

    // ---------------------------------------------------------------- správa ponuky (kuchár/manažér)

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('COOK')")
    public List<PizzaCardDto> findAllForManagement() {
        return pizzaRepository.findAllByOrderByNameAsc()
                .stream().map(PizzaCardDto::from).toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('COOK')")
    public PizzaForm findPizzaForm(String slug) {
        Pizza pizza = findBySlug(slug);

        PizzaForm form = new PizzaForm();
        form.setId(pizza.getId());
        form.setSlug(pizza.getSlug());
        form.setName(pizza.getName());
        form.setDescription(pizza.getDescription());
        form.setImageUrl(pizza.getImageUrl());
        form.setBase(pizza.getBase());
        form.setSmallPrice(activePrice(pizza, PizzaSizeType.SMALL));
        form.setMediumPrice(activePrice(pizza, PizzaSizeType.MEDIUM));
        form.setLargePrice(activePrice(pizza, PizzaSizeType.LARGE));
        form.setIngredientIds(pizza.getIngredients().stream().map(Ingredient::getId).toList());
        form.setTagIds(pizza.getTags().stream().map(Tag::getId).toList());

        return form;
    }

    @Transactional
    @PreAuthorize("hasRole('COOK')")
    public String createPizza(PizzaForm form) {
        validatePrices(form);

        Pizza pizza = new Pizza();
        pizza.setSlug(createUniqueSlug(form.getName()));
        applyForm(pizza, form);

        pizzaRepository.save(pizza);   // kaskáda uloží aj veľkosti
        return pizza.getSlug();
    }

    @Transactional
    @PreAuthorize("hasRole('COOK')")
    public void updatePizza(String slug, PizzaForm form) {
        validatePrices(form);

        Pizza pizza = findBySlug(slug);
        // slug sa pri premenovaní NEMENÍ – odkazy na detail pizze zostanú platné
        applyForm(pizza, form);
        // save() netreba – Hibernate uloží zmeny pri ukončení transakcie
    }

    // vyradenie = soft delete; historické objednávky majú vlastnú kópiu názvu a ceny
    @Transactional
    @PreAuthorize("hasRole('COOK')")
    public void retirePizza(String slug) {
        Pizza pizza = findBySlug(slug);
        if (pizza.isDeleted()) {
            throw new BusinessValidationException("slug", "Pizza už je vyradená z ponuky.");
        }
        pizza.softDelete();
    }

    @Transactional
    @PreAuthorize("hasRole('COOK')")
    public void restorePizza(String slug) {
        Pizza pizza = findBySlug(slug);
        if (!pizza.isDeleted()) {
            throw new BusinessValidationException("slug", "Pizza už je v ponuke.");
        }
        pizza.restore();
    }

    // ---------------------------------------------------------------- pomocné metódy

    private Pizza findBySlug(String slug) {
        return pizzaRepository.findBySlug(slug)
                .orElseThrow(() -> new ObjectNotFoundException("Pizza", slug));
    }

    private void applyForm(Pizza pizza, PizzaForm form) {
        pizza.setName(form.getName().trim());
        pizza.setDescription(blankToNull(form.getDescription()));
        pizza.setImageUrl(blankToNull(form.getImageUrl()));
        pizza.setBase(form.getBase());

        // priradiť je možné iba aktívne (nevyradené) ingrediencie a tagy
        pizza.setIngredients(new HashSet<>(ingredientRepository.findAllById(form.getIngredientIds())
                .stream().filter(i -> !i.isDeleted()).toList()));
        pizza.setTags(new HashSet<>(tagRepository.findAllById(form.getTagIds())
                .stream().filter(t -> !t.isDeleted()).toList()));

        Map<PizzaSizeType, BigDecimal> prices = new EnumMap<>(PizzaSizeType.class);
        prices.put(PizzaSizeType.SMALL, form.getSmallPrice());
        prices.put(PizzaSizeType.MEDIUM, form.getMediumPrice());
        prices.put(PizzaSizeType.LARGE, form.getLargePrice());

        prices.forEach((type, price) -> {
            Optional<PizzaSize> existing = pizza.getSizes().stream()
                    .filter(s -> s.getSize() == type).findFirst();

            if (price == null) {
                // veľkosť sa prestane predávať – len soft delete, objednávky na ňu môžu odkazovať
                existing.filter(s -> !s.isDeleted()).ifPresent(PizzaSize::softDelete);
            } else if (existing.isPresent()) {
                existing.get().setPrice(price);
                existing.get().restore();
            } else {
                PizzaSize size = new PizzaSize();
                size.setSize(type);
                size.setPrice(price);
                pizza.addSize(size);
            }
        });
    }

    // biznis pravidlá cien: aspoň jedna veľkosť a väčšia pizza nesmie byť lacnejšia
    private void validatePrices(PizzaForm form) {
        BigDecimal small = form.getSmallPrice(), medium = form.getMediumPrice(), large = form.getLargePrice();

        if (small == null && medium == null && large == null) {
            throw new BusinessValidationException("mediumPrice", "Pizza musí mať aspoň jednu veľkosť s cenou.");
        }
        if (small != null && medium != null && medium.compareTo(small) < 0) {
            throw new BusinessValidationException("mediumPrice", "Stredná pizza nemôže byť lacnejšia ako malá.");
        }
        BigDecimal smaller = medium != null ? medium : small;
        if (large != null && smaller != null && large.compareTo(smaller) < 0) {
            throw new BusinessValidationException("largePrice", "Veľká pizza nemôže byť lacnejšia ako menšia veľkosť.");
        }
    }

    private BigDecimal activePrice(Pizza pizza, PizzaSizeType type) {
        return pizza.getSizes().stream()
                .filter(s -> s.getSize() == type && !s.isDeleted())
                .map(PizzaSize::getPrice).findFirst().orElse(null);
    }

    // "Gazdovská Špeciál" -> "gazdovska-special"; pri zhode sa pridá -2, -3, ...
    private String createUniqueSlug(String name) {
        String base = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        if (base.isEmpty()) {
            base = "pizza";
        }

        String slug = base;
        int counter = 2;
        while (pizzaRepository.existsBySlug(slug)) {
            slug = base + "-" + counter++;
        }
        return slug;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
