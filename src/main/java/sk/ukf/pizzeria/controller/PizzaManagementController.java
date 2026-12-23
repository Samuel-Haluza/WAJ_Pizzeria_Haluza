package sk.ukf.pizzeria.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.dto.pizza.PizzaForm;
import sk.ukf.pizzeria.exception.BusinessValidationException;
import sk.ukf.pizzeria.service.IngredientService;
import sk.ukf.pizzeria.service.PizzaService;
import sk.ukf.pizzeria.service.TagService;

// správa ponuky – URL /cook/** chráni SecurityFilterChain, metódy service chráni @PreAuthorize
@Controller
@RequestMapping("/cook/pizzas")
public class PizzaManagementController {
    private final PizzaService pizzaService;
    private final IngredientService ingredientService;
    private final TagService tagService;

    public PizzaManagementController(PizzaService pizzaService, IngredientService ingredientService,
                                     TagService tagService) {
        this.pizzaService = pizzaService;
        this.ingredientService = ingredientService;
        this.tagService = tagService;
    }

    @GetMapping
    public String listPizzas(Model model) {
        model.addAttribute("pizzas", pizzaService.findAllForManagement());
        return "pizza/list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("pizzaForm", new PizzaForm());
        addFormOptions(model);
        return "pizza/form";
    }

    @PostMapping
    public String createPizza(@Valid @ModelAttribute("pizzaForm") PizzaForm pizzaForm,
                              BindingResult bindingResult, Model model,
                              RedirectAttributes redirectAttributes) {
        pizzaForm.setId(null);   // nová pizza – id z formulára ignorujeme

        if (bindingResult.hasErrors()) {
            addFormOptions(model);
            return "pizza/form";
        }

        try {
            pizzaService.createPizza(pizzaForm);
        } catch (BusinessValidationException e) {
            bindingResult.rejectValue(e.getField(), "pizza.invalid", e.getMessage());
            addFormOptions(model);
            return "pizza/form";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Pizza " + pizzaForm.getName() + " bola pridaná do ponuky.");
        return "redirect:/cook/pizzas";
    }

    @GetMapping("/{slug}/edit")
    public String showEditForm(@PathVariable String slug, Model model) {
        model.addAttribute("pizzaForm", pizzaService.findPizzaForm(slug));
        addFormOptions(model);
        return "pizza/form";
    }

    @PostMapping("/{slug}")
    public String updatePizza(@PathVariable String slug,
                              @Valid @ModelAttribute("pizzaForm") PizzaForm pizzaForm,
                              BindingResult bindingResult, Model model,
                              RedirectAttributes redirectAttributes) {
        // slug prichádza aj zo skrytého poľa, my ho však vždy nastavíme z URL
        pizzaForm.setSlug(slug);

        if (bindingResult.hasErrors()) {
            addFormOptions(model);
            return "pizza/form";
        }

        try {
            pizzaService.updatePizza(slug, pizzaForm);
        } catch (BusinessValidationException e) {
            bindingResult.rejectValue(e.getField(), "pizza.invalid", e.getMessage());
            addFormOptions(model);
            return "pizza/form";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Zmeny pizze " + pizzaForm.getName() + " boli uložené.");
        return "redirect:/cook/pizzas";
    }

    @PostMapping("/{slug}/retire")
    public String retirePizza(@PathVariable String slug, RedirectAttributes redirectAttributes) {
        try {
            pizzaService.retirePizza(slug);
            redirectAttributes.addFlashAttribute("successMessage", "Pizza bola vyradená z ponuky.");
        } catch (BusinessValidationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/cook/pizzas";
    }

    @PostMapping("/{slug}/restore")
    public String restorePizza(@PathVariable String slug, RedirectAttributes redirectAttributes) {
        try {
            pizzaService.restorePizza(slug);
            redirectAttributes.addFlashAttribute("successMessage", "Pizza bola opäť zaradená do ponuky.");
        } catch (BusinessValidationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/cook/pizzas";
    }

    // zoznamy pre checkboxy – treba ich pridať aj pri opätovnom zobrazení formulára s chybami
    private void addFormOptions(Model model) {
        model.addAttribute("ingredients", ingredientService.findActive());
        model.addAttribute("tags", tagService.findActive());
    }
}
