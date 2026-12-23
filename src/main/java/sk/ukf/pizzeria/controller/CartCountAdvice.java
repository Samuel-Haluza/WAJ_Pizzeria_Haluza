package sk.ukf.pizzeria.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import sk.ukf.pizzeria.config.UserPrincipal;
import sk.ukf.pizzeria.enums.Role;
import sk.ukf.pizzeria.service.CartService;

// počet kusov v košíku pre odznak v hlavičke – pridá sa do modelu každej stránky zákazníka
@ControllerAdvice
public class CartCountAdvice {
    private final CartService cartService;

    public CartCountAdvice(CartService cartService) {
        this.cartService = cartService;
    }

    @ModelAttribute("cartCount")
    public Long cartCount(@AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null || principal.getRole() != Role.CUSTOMER) {
            return null;
        }
        return cartService.countItems(principal.getId());
    }
}
