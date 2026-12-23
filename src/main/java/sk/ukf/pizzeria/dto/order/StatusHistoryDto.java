package sk.ukf.pizzeria.dto.order;

import sk.ukf.pizzeria.entity.OrderStatusHistory;
import sk.ukf.pizzeria.enums.OrderStatus;

import java.time.LocalDateTime;

// jeden krok v histórii stavov objednávky (bonus)
public class StatusHistoryDto {
    private OrderStatus status;
    private LocalDateTime changedAt;

    public static StatusHistoryDto from(OrderStatusHistory history) {
        StatusHistoryDto dto = new StatusHistoryDto();
        dto.status = history.getNewStatus();
        dto.changedAt = history.getChangedAt();
        return dto;
    }

    public OrderStatus getStatus() { return status; }
    public LocalDateTime getChangedAt() { return changedAt; }
}
