package sk.ukf.pizzeria.entity;

import jakarta.persistence.*;
import sk.ukf.pizzeria.enums.PizzaSizeType;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    // kópia názvu, veľkosti a ceny v čase objednania
    @Column(name = "pizza_name", nullable = false, length = 100)
    private String pizzaName;

    @Enumerated(EnumType.STRING)
    @Column(name = "size", nullable = false, length = 10)
    private PizzaSizeType size;

    @Column(name = "unit_price", nullable = false, precision = 8, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    // relácie
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // iba odkaz na pôvodnú veľkosť (môže byť NULL), údaje sa z neho nečítajú
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pizza_size_id")
    private PizzaSize pizzaSize;

    // get a set metódy
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPizzaName() { return pizzaName; }
    public void setPizzaName(String pizzaName) { this.pizzaName = pizzaName; }
    public PizzaSizeType getSize() { return size; }
    public void setSize(PizzaSizeType size) { this.size = size; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public PizzaSize getPizzaSize() { return pizzaSize; }
    public void setPizzaSize(PizzaSize pizzaSize) { this.pizzaSize = pizzaSize; }

    // ďalšie metódy
    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
