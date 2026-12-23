package sk.ukf.pizzeria.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.cart.AddToCartForm;
import sk.ukf.pizzeria.dto.cart.CartDto;
import sk.ukf.pizzeria.dto.cart.CartItemDto;
import sk.ukf.pizzeria.entity.CartItem;
import sk.ukf.pizzeria.entity.Order;
import sk.ukf.pizzeria.entity.OrderItem;
import sk.ukf.pizzeria.entity.PizzaSize;
import sk.ukf.pizzeria.exception.BusinessValidationException;
import sk.ukf.pizzeria.exception.ObjectNotFoundException;
import sk.ukf.pizzeria.repository.CartItemRepository;
import sk.ukf.pizzeria.repository.OrderRepository;
import sk.ukf.pizzeria.repository.PizzaSizeRepository;
import sk.ukf.pizzeria.repository.UserRepository;

import java.util.Optional;

/**
 * Košík je uložený v databáze (cart_items), takže ho zákazník nestratí ani po odhlásení.
 * Každá metóda pracuje IBA s košíkom prihláseného zákazníka (#userId == principal.id).
 */
@Service
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final PizzaSizeRepository pizzaSizeRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public CartService(CartItemRepository cartItemRepository, PizzaSizeRepository pizzaSizeRepository,
                       UserRepository userRepository, OrderRepository orderRepository) {
        this.cartItemRepository = cartItemRepository;
        this.pizzaSizeRepository = pizzaSizeRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER') and #userId == authentication.principal.id")
    public CartDto findCart(Long userId) {
        return new CartDto(cartItemRepository.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .map(CartItemDto::from)
                .toList());
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER') and #userId == authentication.principal.id")
    public long countItems(Long userId) {
        return cartItemRepository.sumQuantityByUserId(userId);
    }

    // vráti text potvrdenia pre používateľa
    @Transactional
    @PreAuthorize("hasRole('CUSTOMER') and #userId == authentication.principal.id")
    public String addItem(Long userId, AddToCartForm form) {
        // do košíka ide iba aktívna veľkosť aktívnej pizze (id z formulára mohol niekto zmeniť)
        PizzaSize size = pizzaSizeRepository.findByIdAndDeletedAtIsNullAndPizzaDeletedAtIsNull(form.getPizzaSizeId())
                .orElseThrow(() -> new BusinessValidationException("pizzaSizeId",
                        "Vybraná pizza alebo veľkosť už nie je v ponuke."));

        Optional<CartItem> existing = cartItemRepository.findByUserIdAndPizzaSizeId(userId, size.getId());
        int newQuantity = form.getQuantity() + existing.map(CartItem::getQuantity).orElse(0);
        if (newQuantity > CartItemDto.MAX_QUANTITY) {
            throw new BusinessValidationException("quantity",
                    "V košíku môžete mať najviac " + CartItemDto.MAX_QUANTITY + " kusov jednej pizze.");
        }

        // rovnaká pizza v rovnakej veľkosti je v košíku iba raz -> zvýšime počet
        if (existing.isPresent()) {
            existing.get().setQuantity(newQuantity);
        } else {
            createItem(userId, size, newQuantity);
        }

        return size.getPizza().getName() + " (" + size.getSize().getLabel().toLowerCase()
                + ") bola pridaná do košíka.";
    }

    @Transactional
    @PreAuthorize("hasRole('CUSTOMER') and #userId == authentication.principal.id")
    public void updateQuantity(Long userId, Long itemId, int quantity) {
        if (quantity < 1 || quantity > CartItemDto.MAX_QUANTITY) {
            throw new BusinessValidationException("quantity",
                    "Počet kusov musí byť od 1 do " + CartItemDto.MAX_QUANTITY + ".");
        }
        findOwnItem(userId, itemId).setQuantity(quantity);
    }

    @Transactional
    @PreAuthorize("hasRole('CUSTOMER') and #userId == authentication.principal.id")
    public void removeItem(Long userId, Long itemId) {
        cartItemRepository.delete(findOwnItem(userId, itemId));
    }

    // bonus „Objednať znova“ – položky starej objednávky vloží do košíka za AKTUÁLNE ceny
    @Transactional
    @PreAuthorize("hasRole('CUSTOMER') and @orderPermission.isCustomerOf(#orderId, authentication)")
    public String addItemsFromOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndCustomerId(orderId, userId)
                .orElseThrow(() -> new ObjectNotFoundException("Objednávka", orderId));

        int added = 0;
        int skipped = 0;
        for (OrderItem orderItem : order.getItems()) {
            Optional<PizzaSize> size = orderItem.getPizzaSize() == null ? Optional.empty()
                    : pizzaSizeRepository.findByIdAndDeletedAtIsNullAndPizzaDeletedAtIsNull(orderItem.getPizzaSize().getId());
            if (size.isEmpty()) {
                skipped++;
                continue;
            }

            Optional<CartItem> existing = cartItemRepository.findByUserIdAndPizzaSizeId(userId, size.get().getId());
            int quantity = Math.min(CartItemDto.MAX_QUANTITY,
                    orderItem.getQuantity() + existing.map(CartItem::getQuantity).orElse(0));
            if (existing.isPresent()) {
                existing.get().setQuantity(quantity);
            } else {
                createItem(userId, size.get(), quantity);
            }
            added++;
        }

        if (added == 0) {
            throw new BusinessValidationException(null, "Žiadna pizza z tejto objednávky už nie je v ponuke.");
        }
        return skipped == 0
                ? "Pizze z objednávky č. " + orderId + " sú v košíku za aktuálne ceny."
                : "Niektoré pizze z objednávky č. " + orderId + " už nie sú v ponuke, ostatné sú v košíku.";
    }

    private void createItem(Long userId, PizzaSize size, int quantity) {
        CartItem item = new CartItem();
        item.setUser(userRepository.getReferenceById(userId));
        item.setPizzaSize(size);
        item.setQuantity(quantity);
        cartItemRepository.save(item);
    }

    // vlastníctvo: cudzia položka sa "nenájde" -> 404, neprezradíme, že existuje
    private CartItem findOwnItem(Long userId, Long itemId) {
        return cartItemRepository.findByIdAndUserId(itemId, userId)
                .orElseThrow(() -> new ObjectNotFoundException("Položka košíka", itemId));
    }
}
