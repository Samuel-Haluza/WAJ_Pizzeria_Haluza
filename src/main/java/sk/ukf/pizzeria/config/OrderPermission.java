package sk.ukf.pizzeria.config;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import sk.ukf.pizzeria.repository.OrderRepository;

/**
 * Pravidlá vlastníctva objednávok pre @PreAuthorize (bean "orderPermission").
 * Odpovedá na otázku KTO smie s objednávkou pracovať. Či to dovolí stav objednávky,
 * kontroluje až OrderService.
 */
@Component
public class OrderPermission {
    private final OrderRepository orderRepository;

    public OrderPermission(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // zákazník vidí a ruší iba SVOJE objednávky
    public boolean isCustomerOf(Long orderId, Authentication authentication) {
        validateId(orderId);

        Long userId = getUserId(authentication);

        if (userId != null && orderRepository.existsByIdAndCustomerId(orderId, userId)) {
            return true;
        }

        throw new AccessDeniedException("Nemáte oprávnenie pracovať s touto objednávkou.");
    }

    // objednávku označí ako pripravenú iba kuchár, ktorý ju prevzal
    public boolean isAssignedCook(Long orderId, Authentication authentication) {
        validateId(orderId);

        Long userId = getUserId(authentication);

        if (userId != null && orderRepository.existsByIdAndCookId(orderId, userId)) {
            return true;
        }

        throw new AccessDeniedException("Túto objednávku pripravuje iný kuchár.");
    }

    // objednávku označí ako doručenú iba kuriér, ktorý ju vezie
    public boolean isAssignedCourier(Long orderId, Authentication authentication) {
        validateId(orderId);

        Long userId = getUserId(authentication);

        if (userId != null && orderRepository.existsByIdAndCourierId(orderId, userId)) {
            return true;
        }

        throw new AccessDeniedException("Túto objednávku vezie iný kuriér.");
    }

    private void validateId(Long orderId) {
        if (orderId == null || orderId < 1) { throw new AccessDeniedException("Neplatná objednávka."); }
    }

    private Long getUserId(Authentication authentication) {
        if (authentication == null ||
            !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            return null;
        }
        return principal.getId();
    }
}
