package sk.ukf.pizzeria.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import sk.ukf.pizzeria.service.PizzaService;
import sk.ukf.pizzeria.service.TagService;

// verejná ponuka – vidí ju aj neprihlásený návštevník
@Controller
public class MenuController {
    private final PizzaService pizzaService;
    private final TagService tagService;

    public MenuController(PizzaService pizzaService, TagService tagService) {
        this.pizzaService = pizzaService;
        this.tagService = tagService;
    }

    // vyhľadávanie podľa názvu (q) a filter podľa tagu (tag = id tagu)
    @GetMapping("/")
    public String viewMenu(@RequestParam(required = false) String q,
                           @RequestParam(required = false) Long tag,
                           Model model) {
        model.addAttribute("pizzas", pizzaService.findMenu(q, tag));
        model.addAttribute("tags", tagService.findActive());
        model.addAttribute("q", q);
        model.addAttribute("selectedTag", tag);
        return "menu/index";
    }

    // detail pizze s jednoznačným slugom v URL, napr. /pizza/quattro-formaggi
    @GetMapping("/pizza/{slug}")
    public String viewPizzaDetail(@PathVariable String slug, Model model) {
        model.addAttribute("pizza", pizzaService.findMenuDetail(slug));
        return "menu/detail";
    }
}
