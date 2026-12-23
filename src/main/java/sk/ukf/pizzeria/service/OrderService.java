package sk.ukf.pizzeria.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.cart.CartItemDto;
import sk.ukf.pizzeria.dto.order.CheckoutForm;
import sk.ukf.pizzeria.dto.order.OrderDetailDto;
import sk.ukf.pizzeria.dto.order.OrderSummaryDto;
import sk.ukf.pizzeria.entity.CartItem;
import sk.ukf.pizzeria.entity.Order;
import sk.ukf.pizzeria.entity.OrderItem;
import sk.ukf.pizzeria.entity.OrderStatusHistory;
import sk.ukf.pizzeria.entity.PizzaSize;
import sk.ukf.pizzeria.entity.User;
import sk.ukf.pizzeria.enums.OrderStatus;
import sk.ukf.pizzeria.exception.BusinessValidationException;
import sk.ukf.pizzeria.exception.InvalidOrderStateException;
import sk.ukf.pizzeria.exception.ObjectNotFoundException;
import sk.ukf.pizzeria.repository.CartItemRepository;
import sk.ukf.pizzeria.repository.OrderRepository;
import sk.ukf.pizzeria.repository.OrderStatusHistoryRepository;
import sk.ukf.pizzeria.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Objednávky zákazníka: vytvorenie z košíka, zoznam, detail a zrušenie.
 * Ceny sa VŽDY počítajú na serveri z aktuálnych cien veľkostí, nikdy z formulára.
 */
@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, OrderStatusHistoryRepository historyRepository,
                        CartItemRepository cartItemRepository, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.historyRepository = historyRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
    }

    // predvyplnenie: adresa z profilu, ak ju zákazník nemá, tak z jeho poslednej objednávky
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER') and #userId == authentication.principal.id")
    public CheckoutForm prepareCheckoutForm(Long userId) {
        User customer = findCustomer(userId);

        CheckoutForm form = new CheckoutForm();
        form.setPhone(customer.getPhone());
        form.setStreet(customer.getStreet());
        form.setCity(customer.getCity());
        form.setPostalCode(customer.getPostalCode());

        if (customer.getStreet() == null) {
            orderRepository.findFirstByCustomerIdOrderByCreatedAtDesc(userId).ifPresent(last -> {
                form.setStreet(last.getDeliveryStreet());
                form.setCity(last.getDeliveryCity());
                form.setPostalCode(last.getDeliveryPostalCode());
            });
        }
        return form;
    }

    // vráti id novej objednávky
    @Transactional
    @PreAuthorize("hasRole('CUSTOMER') and #userId == authentication.principal.id")
    public Long placeOrder(Long userId, CheckoutForm form) {
        User customer = findCustomer(userId);
        List<CartItem> cartItems = cartItemRepository.findByUserIdOrderByCreatedAtAsc(userId);

        if (cartItems.isEmpty()) {
            throw new BusinessValidationException(null, "Košík je prázdny. Najprv si vyberte pizzu.");
        }
        if (cartItems.stream().map(CartItemDto::from).anyMatch(item -> !item.isAvailable())) {
            throw new BusinessValidationException(null,
                    "Niektoré pizze v košíku už nie sú v ponuke. Odstráňte ich z košíka.");
        }

        Order order = new Order();
        order.setCustomer(customer);
        // kópia údajov – neskoršia zmena profilu nezmení starú objednávku
        order.setCustomerName(customer.getFirstName() + " " + customer.getLastName());
        order.setCustomerPhone(form.getPhone().replace(" ", ""));
        order.setDeliveryStreet(form.getStreet().trim());
        order.setDeliveryCity(form.getCity().trim());
        order.setDeliveryPostalCode(normalizePostalCode(form.getPostalCode()));
        order.setNote(form.getNote() == null || form.getNote().isBlank() ? null : form.getNote().trim());
        order.setPaymentMethod(form.getPaymentMethod());
        order.setStatus(OrderStatus.NEW);

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            PizzaSize size = cartItem.getPizzaSize();

            // kópia názvu, veľkosti a ceny – zmena ceny v ponuke sa objednávky nedotkne
            OrderItem item = new OrderItem();
            item.setPizzaSize(size);
            item.setPizzaName(size.getPizza().getName());
            item.setSize(size.getSize());
            item.setUnitPrice(size.getPrice());
            item.setQuantity(cartItem.getQuantity());
            order.addItem(item);

            total = total.add(item.getLineTotal());
        }
        order.setTotalPrice(total);
        order.addStatusHistory(createHistory(null, OrderStatus.NEW, customer));

        orderRepository.save(order);           // kaskáda uloží aj položky a históriu
        cartItemRepository.deleteAll(cartItems);
        return order.getId();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER') and #userId == authentication.principal.id")
    public List<OrderSummaryDto> findMyOrders(Long userId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(userId).stream()
                .map(OrderSummaryDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER') and @orderPermission.isCustomerOf(#orderId, authentication)")
    public OrderDetailDto findMyOrder(Long userId, Long orderId) {
        Order order = findOwnOrder(userId, orderId);
        return OrderDetailDto.from(order, historyRepository.findByOrderIdOrderByChangedAtAscIdAsc(orderId));
    }

    // zrušiť sa dá iba NOVÁ objednávka – keď ju kuchár prevezme, už sa pripravuje
    @Transactional
    @PreAuthorize("hasRole('CUSTOMER') and @orderPermission.isCustomerOf(#orderId, authentication)")
    public void cancelOrder(Long userId, Long orderId) {
        Order order = findOwnOrder(userId, orderId);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidOrderStateException("Objednávka už je zrušená.");
        }
        if (order.getStatus() != OrderStatus.NEW) {
            throw new InvalidOrderStateException("Objednávka je v stave „" + order.getStatus().getLabel()
                    + "“, preto ju už nie je možné zrušiť.");
        }

        order.changeStatus(OrderStatus.CANCELLED, order.getCustomer());
        order.setCancelledAt(LocalDateTime.now());
        // save() netreba – zmenu uloží dirty checking, @Version ustráži súbeh s kuchárom
    }

    private OrderStatusHistory createHistory(OrderStatus oldStatus, OrderStatus newStatus, User changedBy) {
        OrderStatusHistory history = new OrderStatusHistory();
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setChangedBy(changedBy);
        return history;
    }

    private Order findOwnOrder(Long userId, Long orderId) {
        return orderRepository.findByIdAndCustomerId(orderId, userId)
                .orElseThrow(() -> new ObjectNotFoundException("Objednávka", orderId));
    }

    private User findCustomer(Long userId) {
        return userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ObjectNotFoundException("Používateľ", userId));
    }

    // 94901 -> 949 01 (rovnaký tvar ako v profile)
    private String normalizePostalCode(String postalCode) {
        String digits = postalCode.replace(" ", "");
        return digits.substring(0, 3) + " " + digits.substring(3);
    }
}
