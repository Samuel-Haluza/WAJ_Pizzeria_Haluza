package sk.ukf.pizzeria.dto.order;

import sk.ukf.pizzeria.entity.Order;
import sk.ukf.pizzeria.entity.OrderStatusHistory;
import sk.ukf.pizzeria.enums.OrderStatus;
import sk.ukf.pizzeria.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// detail objednávky – adresa a položky sú kópia z času objednania
public class OrderDetailDto {
    private Long id;
    private LocalDateTime createdAt;
    private OrderStatus status;
    private PaymentMethod paymentMethod;
    private BigDecimal totalPrice;
    private String customerName;
    private String customerPhone;
    private String deliveryAddress;
    private String note;
    private List<OrderItemDto> items;
    private List<StatusHistoryDto> history;

    // pre kuchára a kuriéra – história stavov netreba
    public static OrderDetailDto from(Order order) {
        return from(order, List.of());
    }

    public static OrderDetailDto from(Order order, List<OrderStatusHistory> history) {
        OrderDetailDto dto = new OrderDetailDto();
        dto.id = order.getId();
        dto.createdAt = order.getCreatedAt();
        dto.status = order.getStatus();
        dto.paymentMethod = order.getPaymentMethod();
        dto.totalPrice = order.getTotalPrice();
        dto.customerName = order.getCustomerName();
        dto.customerPhone = order.getCustomerPhone();
        dto.deliveryAddress = order.getDeliveryStreet() + ", " + order.getDeliveryPostalCode() + " " + order.getDeliveryCity();
        dto.note = order.getNote();
        dto.items = order.getItems().stream().map(OrderItemDto::from).toList();
        dto.history = history.stream().map(StatusHistoryDto::from).toList();
        return dto;
    }

    public boolean isCancellable() { return status == OrderStatus.NEW; }

    // get metódy
    public Long getId() { return id; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public OrderStatus getStatus() { return status; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public String getCustomerName() { return customerName; }
    public String getCustomerPhone() { return customerPhone; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public String getNote() { return note; }
    public List<OrderItemDto> getItems() { return items; }
    public List<StatusHistoryDto> getHistory() { return history; }
}
