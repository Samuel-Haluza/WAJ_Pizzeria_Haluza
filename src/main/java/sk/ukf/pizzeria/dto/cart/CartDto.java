package sk.ukf.pizzeria.dto.cart;

import java.math.BigDecimal;
import java.util.List;

// celý košík zákazníka – súčet počíta iba dostupné položky
public class CartDto {
    private final List<CartItemDto> items;

    public CartDto(List<CartItemDto> items) {
        this.items = items;
    }

    public List<CartItemDto> getItems() { return items; }

    public boolean isEmpty() { return items.isEmpty(); }

    public boolean isHasUnavailable() {
        return items.stream().anyMatch(item -> !item.isAvailable());
    }

    public int getTotalQuantity() {
        return items.stream().filter(CartItemDto::isAvailable).mapToInt(CartItemDto::getQuantity).sum();
    }

    public BigDecimal getTotal() {
        return items.stream()
                .filter(CartItemDto::isAvailable)
                .map(CartItemDto::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
