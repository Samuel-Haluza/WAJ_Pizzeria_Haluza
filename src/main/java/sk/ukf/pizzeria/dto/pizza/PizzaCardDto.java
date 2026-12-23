package sk.ukf.pizzeria.dto.pizza;

import sk.ukf.pizzeria.entity.Pizza;
import sk.ukf.pizzeria.entity.Tag;

import java.math.BigDecimal;
import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Karta pizze v ponuke a riadok v správe ponuky. */
public class PizzaCardDto {
    public static final String DEFAULT_IMAGE = "/images/pizza-default.webp";
    // abecedné radenie podľa slovenčiny (Č za C, Š za S)
    public static final Collator SLOVAK_ORDER = Collator.getInstance(Locale.forLanguageTag("sk"));

    private Long id;
    private String slug, name, description, imageUrl;
    private boolean vegetarian, vegan, deleted;
    private List<String> tagNames;
    private List<PizzaSizeDto> sizes;

    public PizzaCardDto(Long id, String slug, String name, String description, String imageUrl,
                        boolean vegetarian, boolean vegan, boolean deleted,
                        List<String> tagNames, List<PizzaSizeDto> sizes) {
        this.id = id; this.slug = slug; this.name = name; this.description = description;
        this.imageUrl = imageUrl; this.vegetarian = vegetarian; this.vegan = vegan; this.deleted = deleted;
        this.tagNames = tagNames; this.sizes = sizes;
    }

    public static PizzaCardDto from(Pizza p) {
        List<String> tagNames = p.getTags().stream()
                .filter(t -> !t.isDeleted())
                .map(Tag::getName).sorted(SLOVAK_ORDER).toList();
        List<PizzaSizeDto> sizes = p.getSizes().stream()
                .filter(s -> !s.isDeleted())
                .sorted(Comparator.comparing(s -> s.getSize().ordinal()))
                .map(PizzaSizeDto::from).toList();

        return new PizzaCardDto(p.getId(), p.getSlug(), p.getName(), p.getDescription(), p.getImageUrl(),
                p.isVegetarian(), p.isVegan(), p.isDeleted(), tagNames, sizes);
    }

    // get a set metódy
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public boolean isVegetarian() { return vegetarian; }
    public void setVegetarian(boolean vegetarian) { this.vegetarian = vegetarian; }
    public boolean isVegan() { return vegan; }
    public void setVegan(boolean vegan) { this.vegan = vegan; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
    public List<String> getTagNames() { return tagNames; }
    public void setTagNames(List<String> tagNames) { this.tagNames = tagNames; }
    public List<PizzaSizeDto> getSizes() { return sizes; }
    public void setSizes(List<PizzaSizeDto> sizes) { this.sizes = sizes; }

    // pomocné metódy
    public String getImageOrDefault() {
        return imageUrl != null && !imageUrl.isBlank() ? imageUrl : DEFAULT_IMAGE;
    }

    public BigDecimal getMinPrice() {
        return sizes.stream().map(PizzaSizeDto::getPrice).min(BigDecimal::compareTo).orElse(null);
    }
}
