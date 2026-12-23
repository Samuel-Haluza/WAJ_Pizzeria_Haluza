package sk.ukf.pizzeria.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.pizzeria.entity.Order;
import sk.ukf.pizzeria.enums.OrderStatus;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // zákazník – zoznam a detail IBA vlastných objednávok
    @EntityGraph(attributePaths = "items")
    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    @EntityGraph(attributePaths = {"items", "cook", "courier"})
    Optional<Order> findByIdAndCustomerId(Long id, Long customerId);

    // OrderPermission – je objednávka moja?
    boolean existsByIdAndCustomerId(Long id, Long customerId);

    // OrderPermission – je objednávka pridelená mne (kuchárovi / kuriérovi)?
    boolean existsByIdAndCookId(Long id, Long cookId);

    boolean existsByIdAndCourierId(Long id, Long courierId);

    // pracovníci – detail objednávky s položkami
    @EntityGraph(attributePaths = {"items", "customer", "cook", "courier"})
    Optional<Order> findWithItemsById(Long id);

    // kuchár – nové (neprevzaté) objednávky, najstaršie prvé
    @EntityGraph(attributePaths = "items")
    List<Order> findByStatusAndCookIsNullOrderByCreatedAtAsc(OrderStatus status);

    // kuchár / kuriér – moje rozpracované objednávky
    @EntityGraph(attributePaths = "items")
    List<Order> findByCookIdAndStatusInOrderByCreatedAtAsc(Long cookId, Collection<OrderStatus> statuses);

    @EntityGraph(attributePaths = "items")
    List<Order> findByCourierIdAndStatusInOrderByCreatedAtAsc(Long courierId, Collection<OrderStatus> statuses);

    // kuriér – pripravené objednávky, ktoré si ešte nikto neprevzal
    @EntityGraph(attributePaths = "items")
    List<Order> findByStatusAndCourierIsNullOrderByCreatedAtAsc(OrderStatus status);

    // AJAX upozornenie kuchára na nové objednávky
    long countByStatusAndCookIsNull(OrderStatus status);

    // posledná objednávka zákazníka (predvyplnenie adresy, zľava)
    Optional<Order> findFirstByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
