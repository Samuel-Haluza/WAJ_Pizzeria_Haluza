package sk.ukf.pizzeria.dto.order;

import sk.ukf.pizzeria.entity.Order;
import sk.ukf.pizzeria.entity.OrderItem;
import sk.ukf.pizzeria.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

// riadok v zozname „Moje objednávky“
public class OrderSummaryDto {
    private Long id;
    private LocalDateTime createdAt;
    private OrderStatus status;
    private BigDecimal totalPrice;
    private String itemsSummary;

    public static OrderSummaryDto from(Order order) {
        OrderSummaryDto dto = new OrderSummaryDto();
        dto.id = order.getId();
        dto.createdAt = order.getCreatedAt();
        dto.status = order.getStatus();
        dto.totalPrice = order.getTotalPrice();
        // napr. "2× Margherita (stredná), 1× Hawaii (veľká)"
        dto.itemsSummary = order.getItems().stream()
                .map(OrderSummaryDto::describe)
                .collect(Collectors.joining(", "));
        return dto;
    }

    private static String describe(OrderItem item) {
        return item.getQuantity() + "× " + item.getPizzaName() + " (" + item.getSize().getLabel().toLowerCase() + ")";
    }

    public boolean isCancellable() { return status == OrderStatus.NEW; }

    // get metódy
    public Long getId() { return id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public String getItemsSummary() { return itemsSummary; }
}
