package sk.ukf.pizzeria.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

// vlastná 403 stránka, na ktorú presmeruje SecurityFilterChain (accessDeniedPage).
// @RequestMapping (nie @GetMapping): Spring Security sem prepošle aj zamietnutý POST
// (napr. formulár bez CSRF tokenu) a ten musí tiež skončiť stránkou 403.
@Controller
public class ErrorPageController {

    @RequestMapping("/error/forbidden")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String forbidden(Model model) {
        model.addAttribute("statusCode", 403);
        model.addAttribute("errorTitle", "Prístup zamietnutý");
        model.addAttribute("errorMessage", "Na zobrazenie tejto stránky nemáte oprávnenie.");
        return "error/error";
    }
}
