package sk.ukf.pizzeria.dto.pizza;

import sk.ukf.pizzeria.entity.PizzaSize;
import sk.ukf.pizzeria.enums.PizzaSizeType;

import java.math.BigDecimal;

public class PizzaSizeDto {
    private Long id;
    private PizzaSizeType size;
    private BigDecimal price;

    public PizzaSizeDto(Long id, PizzaSizeType size, BigDecimal price) {
        this.id = id; this.size = size; this.price = price;
    }

    public static PizzaSizeDto from(PizzaSize s) {
        return new PizzaSizeDto(s.getId(), s.getSize(), s.getPrice());
    }

    // get a set metódy
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public PizzaSizeType getSize() { return size; }
    public void setSize(PizzaSizeType size) { this.size = size; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    // pomocné metódy
    public String getLabel() { return size.getLabel() + " (" + size.getDiameterCm() + " cm)"; }
}
