package sk.ukf.pizzeria.dto.order;

import sk.ukf.pizzeria.entity.OrderItem;

import java.math.BigDecimal;

// položka objednávky – údaje sú KÓPIA z času objednania (nečítame aktuálnu pizzu)
public class OrderItemDto {
    private String pizzaName;
    private String sizeLabel;
    private BigDecimal unitPrice;
    private int quantity;

    public static OrderItemDto from(OrderItem item) {
        OrderItemDto dto = new OrderItemDto();
        dto.pizzaName = item.getPizzaName();
        dto.sizeLabel = item.getSize().getLabel() + " (" + item.getSize().getDiameterCm() + " cm)";
        dto.unitPrice = item.getUnitPrice();
        dto.quantity = item.getQuantity();
        return dto;
    }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    // get metódy
    public String getPizzaName() { return pizzaName; }
    public String getSizeLabel() { return sizeLabel; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
}
