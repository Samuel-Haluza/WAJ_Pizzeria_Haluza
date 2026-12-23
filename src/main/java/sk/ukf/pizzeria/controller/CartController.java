package sk.ukf.pizzeria.controller;

import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.config.UserPrincipal;
import sk.ukf.pizzeria.dto.cart.AddToCartForm;
import sk.ukf.pizzeria.exception.BusinessValidationException;
import sk.ukf.pizzeria.service.CartService;

// košík zákazníka – URL /customer/** smie iba ROLE_CUSTOMER
@Controller
@RequestMapping("/customer/cart")
public class CartController {
    private final CartService cartService;
    private final MessageSource messageSource;

    public CartController(CartService cartService, MessageSource messageSource) {
        this.cartService = cartService;
        this.messageSource = messageSource;
    }

    @GetMapping
    public String showCart(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        model.addAttribute("cart", cartService.findCart(principal.getId()));
        return "cart/index";
    }

    // formulár je na detaile pizze -> po pridaní sa vrátime späť na detail (PRG)
    @PostMapping("/add")
    public String addToCart(@AuthenticationPrincipal UserPrincipal principal,
                            @Valid @ModelAttribute AddToCartForm form,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            // hlášku (aj typeMismatch z messages.properties) preložíme cez MessageSource
            redirectAttributes.addFlashAttribute("cartError",
                    messageSource.getMessage(bindingResult.getAllErrors().getFirst(), LocaleContextHolder.getLocale()));
            return redirectToPizza(form.getSlug(), redirectAttributes);
        }

        try {
            redirectAttributes.addFlashAttribute("cartSuccess", cartService.addItem(principal.getId(), form));
        } catch (BusinessValidationException e) {
            redirectAttributes.addFlashAttribute("cartError", e.getMessage());
            // vyradená pizza už nemá detail -> hlášku ukážeme v ponuke
            if ("pizzaSizeId".equals(e.getField())) {
                return "redirect:/";
            }
        }
        return redirectToPizza(form.getSlug(), redirectAttributes);
    }

    @PostMapping("/items/{id}/quantity")
    public String updateQuantity(@AuthenticationPrincipal UserPrincipal principal,
                                 @PathVariable Long id,
                                 @RequestParam(required = false) Integer quantity,
                                 RedirectAttributes redirectAttributes) {
        try {
            cartService.updateQuantity(principal.getId(), id, quantity == null ? 0 : quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Počet kusov bol zmenený.");
        } catch (BusinessValidationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/customer/cart";
    }

    @PostMapping("/items/{id}/delete")
    public String removeItem(@AuthenticationPrincipal UserPrincipal principal,
                             @PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        cartService.removeItem(principal.getId(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Položka bola odstránená z košíka.");
        return "redirect:/customer/cart";
    }

    // slug vkladáme ako parameter šablóny -> Spring ho zakóduje, nedá sa ním presmerovať inam
    private String redirectToPizza(String slug, RedirectAttributes redirectAttributes) {
        if (slug == null || slug.isBlank()) {
            return "redirect:/";
        }
        redirectAttributes.addAttribute("slug", slug);
        return "redirect:/pizza/{slug}";
    }
}
