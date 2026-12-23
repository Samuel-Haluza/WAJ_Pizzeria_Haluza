package sk.ukf.pizzeria.controller;

import jakarta.validation.Valid;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.config.UserPrincipal;
import sk.ukf.pizzeria.dto.cart.CartDto;
import sk.ukf.pizzeria.dto.order.CheckoutForm;
import sk.ukf.pizzeria.exception.BusinessValidationException;
import sk.ukf.pizzeria.exception.InvalidOrderStateException;
import sk.ukf.pizzeria.service.CartService;
import sk.ukf.pizzeria.service.OrderService;

// objednávky zákazníka – URL /customer/** smie iba ROLE_CUSTOMER, vlastníctvo stráži OrderPermission
@Controller
@RequestMapping("/customer")
public class OrderController {
    private final OrderService orderService;
    private final CartService cartService;

    public OrderController(OrderService orderService, CartService cartService) {
        this.orderService = orderService;
        this.cartService = cartService;
    }

    @GetMapping("/checkout")
    public String showCheckout(@AuthenticationPrincipal UserPrincipal principal,
                               Model model, RedirectAttributes redirectAttributes) {
        CartDto cart = cartService.findCart(principal.getId());
        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Košík je prázdny. Najprv si vyberte pizzu.");
            return "redirect:/customer/cart";
        }

        model.addAttribute("cart", cart);
        model.addAttribute("checkoutForm", orderService.prepareCheckoutForm(principal.getId()));
        return "order/checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(@AuthenticationPrincipal UserPrincipal principal,
                             @Valid @ModelAttribute("checkoutForm") CheckoutForm form,
                             BindingResult bindingResult,
                             Model model, RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("cart", cartService.findCart(principal.getId()));
            return "order/checkout";
        }

        Long orderId;
        try {
            orderId = orderService.placeOrder(principal.getId(), form);
        } catch (BusinessValidationException e) {
            // chyba košíka (prázdny, vyradená pizza) -> späť do košíka s hláškou
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/customer/cart";
        }

        redirectAttributes.addFlashAttribute("successMessage",
                "Ďakujeme! Objednávka č. " + orderId + " bola odoslaná do kuchyne.");
        redirectAttributes.addAttribute("id", orderId);
        return "redirect:/customer/orders/{id}";
    }

    @GetMapping("/orders")
    public String showMyOrders(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        model.addAttribute("orders", orderService.findMyOrders(principal.getId()));
        return "order/list";
    }

    @GetMapping("/orders/{id}")
    public String showMyOrder(@AuthenticationPrincipal UserPrincipal principal,
                              @PathVariable Long id, Model model) {
        model.addAttribute("order", orderService.findMyOrder(principal.getId(), id));
        return "order/detail";
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancelOrder(@AuthenticationPrincipal UserPrincipal principal,
                              @PathVariable Long id,
                              RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelOrder(principal.getId(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Objednávka č. " + id + " bola zrušená.");
        } catch (InvalidOrderStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (ObjectOptimisticLockingFailureException e) {
            // kuchár objednávku prevzal v tej istej chvíli
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Objednávku medzitým prevzal kuchár, preto ju nie je možné zrušiť.");
        }
        redirectAttributes.addAttribute("id", id);
        return "redirect:/customer/orders/{id}";
    }

    // bonus: položky starej objednávky vloží do košíka za aktuálne ceny
    @PostMapping("/orders/{id}/reorder")
    public String reorder(@AuthenticationPrincipal UserPrincipal principal,
                          @PathVariable Long id,
                          RedirectAttributes redirectAttributes) {
        try {
            redirectAttributes.addFlashAttribute("successMessage", cartService.addItemsFromOrder(principal.getId(), id));
        } catch (BusinessValidationException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addAttribute("id", id);
            return "redirect:/customer/orders/{id}";
        }
        return "redirect:/customer/cart";
    }
}
