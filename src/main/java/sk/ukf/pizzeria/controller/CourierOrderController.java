package sk.ukf.pizzeria.controller;

import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.config.UserPrincipal;
import sk.ukf.pizzeria.exception.InvalidOrderStateException;
import sk.ukf.pizzeria.service.OrderWorkflowService;

// rozvoz – URL /courier/** smie iba ROLE_COURIER
@Controller
@RequestMapping("/courier/orders")
public class CourierOrderController {
    private final OrderWorkflowService workflowService;

    public CourierOrderController(OrderWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @GetMapping
    public String showBoard(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        model.addAttribute("readyOrders", workflowService.findReadyOrders());
        model.addAttribute("myOrders", workflowService.findCourierOrders(principal.getId()));
        return "courier/orders";
    }

    @PostMapping("/{id}/take")
    public String takeDelivery(@AuthenticationPrincipal UserPrincipal principal,
                               @PathVariable Long id,
                               RedirectAttributes redirectAttributes) {
        try {
            workflowService.takeDelivery(principal.getId(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Objednávka č. " + id + " je na ceste k zákazníkovi.");
        } catch (InvalidOrderStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (ObjectOptimisticLockingFailureException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Objednávku č. " + id + " medzitým prevzal iný kuriér.");
        }
        return "redirect:/courier/orders";
    }

    @PostMapping("/{id}/delivered")
    public String markDelivered(@AuthenticationPrincipal UserPrincipal principal,
                                @PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        try {
            workflowService.markDelivered(principal.getId(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Objednávka č. " + id + " bola doručená.");
        } catch (InvalidOrderStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/courier/orders";
    }
}
