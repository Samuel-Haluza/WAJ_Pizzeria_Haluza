package sk.ukf.pizzeria;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.entity.Order;
import sk.ukf.pizzeria.entity.Pizza;
import sk.ukf.pizzeria.enums.OrderStatus;
import sk.ukf.pizzeria.repository.*;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Overenie mapovania entít a vlastných repository metód nad demo dátami
 * (vyžaduje bežiacu DB: docker compose up -d).
 */
@SpringBootTest
@Transactional
class RepositoryTests {

    @Autowired PizzaRepository pizzaRepository;
    @Autowired PizzaSizeRepository pizzaSizeRepository;
    @Autowired CartItemRepository cartItemRepository;
    @Autowired OrderRepository orderRepository;
    @Autowired UserRepository userRepository;
    @Autowired TagRepository tagRepository;
    @Autowired OrderStatusHistoryRepository historyRepository;

    @Test
    void searchMenuByNameAndTag() {
        assertEquals(10, pizzaRepository.searchMenu(null, null).size(), "vyradená Funghi sa nezobrazí");
        assertEquals(List.of("Margherita"),
                pizzaRepository.searchMenu("marg", null).stream().map(Pizza::getName).toList());
        assertEquals(2, pizzaRepository.searchMenu(null, 5L).size(), "tag Novinka");
        assertEquals(List.of("Di Mare", "Di Parma"),
                pizzaRepository.searchMenu("di", 5L).stream().map(Pizza::getName).toList());
    }

    @Test
    void pizzaDetailWithVeganLogic() {
        Pizza vegetariana = pizzaRepository.findBySlugAndDeletedAtIsNull("vegetariana").orElseThrow();
        assertEquals(3, vegetariana.getSizes().size(), "veľkosti sa nesmú duplikovať");
        assertEquals(7, vegetariana.getIngredients().size());
        assertTrue(vegetariana.isVegetarian());
        assertFalse(vegetariana.isVegan(), "mozzarella nie je vegánska");
        Pizza bianco = pizzaRepository.findBySlugAndDeletedAtIsNull("bianco").orElseThrow();
        assertFalse(bianco.isVegetarian(), "prosciutto");
        assertTrue(pizzaRepository.findBySlugAndDeletedAtIsNull("funghi").isEmpty());
        assertTrue(pizzaRepository.findBySlug("funghi").isPresent());
    }

    @Test
    void retiredPizzaCannotBeAddedToCart() {
        assertTrue(pizzaSizeRepository.findByIdAndDeletedAtIsNullAndPizzaDeletedAtIsNull(32L).isEmpty());
        assertTrue(pizzaSizeRepository.findByIdAndDeletedAtIsNullAndPizzaDeletedAtIsNull(23L).isPresent());
    }

    @Test
    void cartAndOwnership() {
        assertEquals(2, cartItemRepository.findByUserIdOrderByCreatedAtAsc(1L).size());
        assertTrue(cartItemRepository.findByIdAndUserId(1L, 2L).isEmpty(), "cudzí košík");
    }

    @Test
    void ordersForRoles() {
        assertEquals(5, orderRepository.findByCustomerIdOrderByCreatedAtDesc(1L).size());
        assertTrue(orderRepository.findByIdAndCustomerId(2L, 1L).isEmpty(), "cudzia objednávka");
        assertEquals(2, orderRepository.countByStatusAndCookIsNull(OrderStatus.NEW));
        assertEquals(1, orderRepository.findByStatusAndCourierIsNullOrderByCreatedAtAsc(OrderStatus.READY).size());

        // historické údaje: stará cena a vyradená pizza zostali v objednávke
        Order old = orderRepository.findWithItemsById(8L).orElseThrow();
        assertEquals(new BigDecimal("8.50"), old.getItems().get(0).getUnitPrice());
        assertEquals("Funghi", old.getItems().get(1).getPizzaName());
        assertEquals("Kmeťova 3", old.getDeliveryStreet());
        assertEquals(5, historyRepository.findByOrderIdOrderByChangedAtAscIdAsc(8L).size());
    }

    @Test
    void usersAndTags() {
        assertTrue(userRepository.existsByEmail("kuchar@pizzeria.sk"));
        assertTrue(userRepository.findByEmailAndDeletedAtIsNull("kurier@pizzeria.sk").isPresent());
        assertEquals(5, tagRepository.findAllByDeletedAtIsNullOrderByNameAsc().size());
    }
}
