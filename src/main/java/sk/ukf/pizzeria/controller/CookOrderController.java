package sk.ukf.pizzeria.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.config.UserPrincipal;
import sk.ukf.pizzeria.exception.InvalidOrderStateException;
import sk.ukf.pizzeria.service.OrderWorkflowService;

import java.util.Map;

// kuchyňa – URL /cook/** smie iba ROLE_COOK
@Controller
@RequestMapping("/cook/orders")
public class CookOrderController {
    private final OrderWorkflowService workflowService;

    public CookOrderController(OrderWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @GetMapping
    public String showBoard(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        model.addAttribute("newOrders", workflowService.findNewOrders());
        model.addAttribute("myOrders", workflowService.findCookOrders(principal.getId()));
        return "cook/orders";
    }

    // AJAX: stránka sa každých 15 s opýta, koľko je nových objednávok (GET -> CSRF token netreba)
    @GetMapping("/new-count")
    @ResponseBody
    public ResponseEntity<Map<String, Long>> countNewOrders() {
        return ResponseEntity.ok(Map.of("count", workflowService.countNewOrders()));
    }

    @PostMapping("/{id}/take")
    public String takeOrder(@AuthenticationPrincipal UserPrincipal principal,
                            @PathVariable Long id,
                            RedirectAttributes redirectAttributes) {
        try {
            workflowService.takeOrder(principal.getId(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Objednávka č. " + id + " je vaša, môžete ju pripravovať.");
        } catch (InvalidOrderStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (ObjectOptimisticLockingFailureException e) {
            // dvaja kuchári klikli v tej istej chvíli -> uspel iba prvý
            redirectAttributes.addFlashAttribute("errorMessage", "Objednávku č. " + id + " medzitým prevzal iný kuchár.");
        }
        return "redirect:/cook/orders";
    }

    @PostMapping("/{id}/ready")
    public String markReady(@AuthenticationPrincipal UserPrincipal principal,
                            @PathVariable Long id,
                            RedirectAttributes redirectAttributes) {
        try {
            workflowService.markReady(principal.getId(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Objednávka č. " + id + " je pripravená na rozvoz.");
        } catch (InvalidOrderStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/cook/orders";
    }
}
