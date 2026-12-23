package sk.ukf.pizzeria.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.ingredient.IngredientDto;
import sk.ukf.pizzeria.dto.ingredient.IngredientForm;
import sk.ukf.pizzeria.entity.Ingredient;
import sk.ukf.pizzeria.exception.BusinessValidationException;
import sk.ukf.pizzeria.exception.ObjectNotFoundException;
import sk.ukf.pizzeria.repository.IngredientRepository;

import java.util.List;

@Service
public class IngredientService {
    private final IngredientRepository ingredientRepository;

    public IngredientService(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    // na výber vo formulári pizze
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('COOK')")
    public List<IngredientDto> findActive() {
        return ingredientRepository.findAllByDeletedAtIsNullOrderByNameAsc()
                .stream().map(IngredientDto::from).toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('COOK')")
    public List<IngredientDto> findAllForManagement() {
        return ingredientRepository.findAllByOrderByNameAsc()
                .stream().map(IngredientDto::withUsage).toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('COOK')")
    public IngredientForm findIngredientForm(Long id) {
        Ingredient ingredient = findById(id);

        IngredientForm form = new IngredientForm();
        form.setId(ingredient.getId());
        form.setName(ingredient.getName());
        form.setVegetarian(ingredient.isVegetarian());
        form.setVegan(ingredient.isVegan());
        return form;
    }

    @Transactional
    @PreAuthorize("hasRole('COOK')")
    public void createIngredient(IngredientForm form) {
        validate(form);
        if (ingredientRepository.existsByNameIgnoreCase(form.getName().trim())) {
            throw new BusinessValidationException("name", "Ingrediencia s týmto názvom už existuje.");
        }

        Ingredient ingredient = new Ingredient();
        apply(ingredient, form);
        ingredientRepository.save(ingredient);
    }

    @Transactional
    @PreAuthorize("hasRole('COOK')")
    public void updateIngredient(Long id, IngredientForm form) {
        validate(form);
        if (ingredientRepository.existsByNameIgnoreCaseAndIdNot(form.getName().trim(), id)) {
            throw new BusinessValidationException("name", "Ingrediencia s týmto názvom už existuje.");
        }

        apply(findById(id), form);
    }

    @Transactional
    @PreAuthorize("hasRole('COOK')")
    public void retireIngredient(Long id) {
        findById(id).softDelete();
    }

    @Transactional
    @PreAuthorize("hasRole('COOK')")
    public void restoreIngredient(Long id) {
        findById(id).restore();
    }

    private Ingredient findById(Long id) {
        return ingredientRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Ingrediencia", id));
    }

    // biznis pravidlo: vegánska surovina je vždy aj vegetariánska (rovnako to stráži CHECK v DB)
    private void validate(IngredientForm form) {
        if (form.isVegan() && !form.isVegetarian()) {
            throw new BusinessValidationException("vegan", "Vegánska ingrediencia musí byť aj vegetariánska.");
        }
    }

    private void apply(Ingredient ingredient, IngredientForm form) {
        ingredient.setName(form.getName().trim());
        ingredient.setVegetarian(form.isVegetarian());
        ingredient.setVegan(form.isVegan());
    }
}
