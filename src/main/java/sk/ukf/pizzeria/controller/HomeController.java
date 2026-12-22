package sk.ukf.pizzeria.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// dočasná úvodná stránka – na deň 4 ju nahradí ponuka pízz
@Controller
public class HomeController {

    @GetMapping("/")
    public String index() {
        return "home/index";
    }
}
