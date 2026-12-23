package sk.ukf.pizzeria.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.dto.ingredient.IngredientForm;
import sk.ukf.pizzeria.exception.BusinessValidationException;
import sk.ukf.pizzeria.service.IngredientService;

@Controller
@RequestMapping("/cook/ingredients")
public class IngredientController {
    private final IngredientService ingredientService;

    public IngredientController(IngredientService ingredientService) {
        this.ingredientService = ingredientService;
    }

    @GetMapping
    public String listIngredients(Model model) {
        model.addAttribute("ingredients", ingredientService.findAllForManagement());
        return "ingredient/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("ingredientForm", new IngredientForm());
        return "ingredient/form";
    }

    @PostMapping
    public String createIngredient(@Valid @ModelAttribute("ingredientForm") IngredientForm form,
                                   BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        form.setId(null);
        if (bindingResult.hasErrors()) { return "ingredient/form"; }

        try {
            ingredientService.createIngredient(form);
        } catch (BusinessValidationException e) {
            bindingResult.rejectValue(e.getField(), "ingredient.invalid", e.getMessage());
            return "ingredient/form";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Ingrediencia bola pridaná.");
        return "redirect:/cook/ingredients";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("ingredientForm", ingredientService.findIngredientForm(id));
        return "ingredient/form";
    }

    @PostMapping("/{id}")
    public String updateIngredient(@PathVariable Long id,
                                   @Valid @ModelAttribute("ingredientForm") IngredientForm form,
                                   BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        form.setId(id);   // id vždy z URL, nie zo skrytého poľa
        if (bindingResult.hasErrors()) { return "ingredient/form"; }

        try {
            ingredientService.updateIngredient(id, form);
        } catch (BusinessValidationException e) {
            bindingResult.rejectValue(e.getField(), "ingredient.invalid", e.getMessage());
            return "ingredient/form";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Ingrediencia bola uložená.");
        return "redirect:/cook/ingredients";
    }

    @PostMapping("/{id}/delete")
    public String retireIngredient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        ingredientService.retireIngredient(id);
        redirectAttributes.addFlashAttribute("successMessage", "Ingrediencia bola vyradená.");
        return "redirect:/cook/ingredients";
    }

    @PostMapping("/{id}/restore")
    public String restoreIngredient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        ingredientService.restoreIngredient(id);
        redirectAttributes.addFlashAttribute("successMessage", "Ingrediencia bola obnovená.");
        return "redirect:/cook/ingredients";
    }
}
