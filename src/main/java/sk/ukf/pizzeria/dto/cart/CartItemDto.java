package sk.ukf.pizzeria.dto.cart;

import sk.ukf.pizzeria.dto.pizza.PizzaCardDto;
import sk.ukf.pizzeria.entity.CartItem;
import sk.ukf.pizzeria.entity.Pizza;
import sk.ukf.pizzeria.entity.PizzaSize;

import java.math.BigDecimal;

// jedna položka košíka – cena je vždy AKTUÁLNA cena veľkosti
public class CartItemDto {
    public static final int MAX_QUANTITY = 20;

    private Long id;
    private String pizzaName;
    private String slug;
    private String imageUrl;
    private String sizeLabel;
    private BigDecimal unitPrice;
    private int quantity;
    private boolean available;

    public static CartItemDto from(CartItem item) {
        PizzaSize size = item.getPizzaSize();
        Pizza pizza = size.getPizza();

        CartItemDto dto = new CartItemDto();
        dto.id = item.getId();
        dto.pizzaName = pizza.getName();
        dto.slug = pizza.getSlug();
        dto.imageUrl = pizza.getImageUrl() != null && !pizza.getImageUrl().isBlank()
                ? pizza.getImageUrl() : PizzaCardDto.DEFAULT_IMAGE;
        dto.sizeLabel = size.getSize().getLabel() + " (" + size.getSize().getDiameterCm() + " cm)";
        dto.unitPrice = size.getPrice();
        dto.quantity = item.getQuantity();
        // pizzu alebo veľkosť mohol kuchár medzitým vyradiť z ponuky
        dto.available = size.getDeletedAt() == null && pizza.getDeletedAt() == null;
        return dto;
    }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    // get metódy
    public Long getId() { return id; }
    public String getPizzaName() { return pizzaName; }
    public String getSlug() { return slug; }
    public String getImageUrl() { return imageUrl; }
    public String getSizeLabel() { return sizeLabel; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public boolean isAvailable() { return available; }
    public int getMaxQuantity() { return MAX_QUANTITY; }
}
