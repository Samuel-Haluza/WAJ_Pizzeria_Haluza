package sk.ukf.pizzeria.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.order.OrderDetailDto;
import sk.ukf.pizzeria.entity.Order;
import sk.ukf.pizzeria.enums.OrderStatus;
import sk.ukf.pizzeria.exception.InvalidOrderStateException;
import sk.ukf.pizzeria.exception.ObjectNotFoundException;
import sk.ukf.pizzeria.repository.OrderRepository;
import sk.ukf.pizzeria.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Práca kuchára a kuriéra so stavmi objednávky:
 * NOVÁ -> (kuchár prevezme) V PRÍPRAVE -> (kuchár) PRIPRAVENÁ
 *      -> (kuriér prevezme) NA ROZVOZE -> (kuriér) DORUČENÁ.
 * KTO smie akciu urobiť, stráži @PreAuthorize + OrderPermission.
 * ČI to dovolí stav objednávky, kontroluje táto trieda (InvalidOrderStateException -> 409).
 */
@Service
public class OrderWorkflowService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public OrderWorkflowService(OrderRepository orderRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // ---------- kuchár ----------

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('COOK')")
    public List<OrderDetailDto> findNewOrders() {
        return orderRepository.findByStatusAndCookIsNullOrderByCreatedAtAsc(OrderStatus.NEW).stream()
                .map(OrderDetailDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('COOK') and #cookId == authentication.principal.id")
    public List<OrderDetailDto> findCookOrders(Long cookId) {
        return orderRepository.findByCookIdAndStatusInOrderByCreatedAtAsc(cookId, List.of(OrderStatus.IN_PREPARATION))
                .stream()
                .map(OrderDetailDto::from)
                .toList();
    }

    // AJAX – počet nových objednávok, ktoré ešte nikto neprevzal
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('COOK')")
    public long countNewOrders() {
        return orderRepository.countByStatusAndCookIsNull(OrderStatus.NEW);
    }

    @Transactional
    @PreAuthorize("hasRole('COOK') and #cookId == authentication.principal.id")
    public void takeOrder(Long cookId, Long orderId) {
        Order order = findOrder(orderId);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStateException("Zákazník objednávku č. " + orderId + " medzitým zrušil.");
        }
        if (order.getCook() != null && order.getCook().getId().equals(cookId)) {
            throw new InvalidOrderStateException("Objednávku č. " + orderId + " už pripravujete.");
        }
        // druhá kontrola popri @Version – objednávku už mohol prevziať iný kuchár
        if (order.getStatus() != OrderStatus.NEW || order.getCook() != null) {
            throw new InvalidOrderStateException("Objednávku č. " + orderId + " už prevzal iný kuchár.");
        }

        order.setCook(userRepository.getReferenceById(cookId));
        order.changeStatus(OrderStatus.IN_PREPARATION, order.getCook());
    }

    @Transactional
    @PreAuthorize("hasRole('COOK') and @orderPermission.isAssignedCook(#orderId, authentication)")
    public void markReady(Long cookId, Long orderId) {
        Order order = findOrder(orderId);
        requireStatus(order, OrderStatus.IN_PREPARATION);

        order.changeStatus(OrderStatus.READY, userRepository.getReferenceById(cookId));
    }

    // ---------- kuriér ----------

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('COURIER')")
    public List<OrderDetailDto> findReadyOrders() {
        return orderRepository.findByStatusAndCourierIsNullOrderByCreatedAtAsc(OrderStatus.READY).stream()
                .map(OrderDetailDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('COURIER') and #courierId == authentication.principal.id")
    public List<OrderDetailDto> findCourierOrders(Long courierId) {
        return orderRepository.findByCourierIdAndStatusInOrderByCreatedAtAsc(courierId, List.of(OrderStatus.IN_DELIVERY))
                .stream()
                .map(OrderDetailDto::from)
                .toList();
    }

    @Transactional
    @PreAuthorize("hasRole('COURIER') and #courierId == authentication.principal.id")
    public void takeDelivery(Long courierId, Long orderId) {
        Order order = findOrder(orderId);

        if (order.getCourier() != null && order.getCourier().getId().equals(courierId)) {
            throw new InvalidOrderStateException("Objednávku č. " + orderId + " už veziete.");
        }
        if (order.getCourier() != null) {
            throw new InvalidOrderStateException("Objednávku č. " + orderId + " už vezie iný kuriér.");
        }
        requireStatus(order, OrderStatus.READY);

        order.setCourier(userRepository.getReferenceById(courierId));
        order.changeStatus(OrderStatus.IN_DELIVERY, order.getCourier());
    }

    @Transactional
    @PreAuthorize("hasRole('COURIER') and @orderPermission.isAssignedCourier(#orderId, authentication)")
    public void markDelivered(Long courierId, Long orderId) {
        Order order = findOrder(orderId);
        requireStatus(order, OrderStatus.IN_DELIVERY);

        order.changeStatus(OrderStatus.DELIVERED, userRepository.getReferenceById(courierId));
        order.setDeliveredAt(LocalDateTime.now());
    }

    // ---------- pomocné ----------

    private void requireStatus(Order order, OrderStatus expected) {
        if (order.getStatus() != expected) {
            throw new InvalidOrderStateException("Objednávka č. " + order.getId() + " je v stave „"
                    + order.getStatus().getLabel() + "“, táto akcia teraz nie je možná.");
        }
    }

    private Order findOrder(Long orderId) {
        return orderRepository.findWithItemsById(orderId)
                .orElseThrow(() -> new ObjectNotFoundException("Objednávka", orderId));
    }
}
