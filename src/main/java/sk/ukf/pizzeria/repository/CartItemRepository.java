package sk.ukf.pizzeria.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sk.ukf.pizzeria.entity.CartItem;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // obsah košíka aj s veľkosťou a pizzou (bez N+1)
    @EntityGraph(attributePaths = {"pizzaSize", "pizzaSize.pizza"})
    List<CartItem> findByUserIdOrderByCreatedAtAsc(Long userId);

    // rovnaká veľkosť je v košíku iba raz -> pri pridaní sa zvýši množstvo
    Optional<CartItem> findByUserIdAndPizzaSizeId(Long userId, Long pizzaSizeId);

    // vlastníctvo: zákazník môže meniť iba položku vo SVOJOM košíku
    Optional<CartItem> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    // počet kusov v košíku (odznak v hlavičke)
    @Query("select coalesce(sum(c.quantity), 0) from CartItem c where c.user.id = :userId")
    long sumQuantityByUserId(@Param("userId") Long userId);

    void deleteByUserId(Long userId);                                   // vyprázdnenie po objednaní
}
