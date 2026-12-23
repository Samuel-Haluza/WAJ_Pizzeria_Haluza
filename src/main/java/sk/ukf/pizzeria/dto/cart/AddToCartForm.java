package sk.ukf.pizzeria.dto.cart;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Pridanie pizze do košíka z detailu pizze.
 * Cenu ani názov z formulára neberieme – server ich zistí z pizza_sizes podľa id.
 */
public class AddToCartForm {

    // iba na návrat na detail pizze, údaje sa z neho nečítajú
    private String slug;

    @NotNull(message = "Vyberte veľkosť pizze.")
    private Long pizzaSizeId;

    @NotNull(message = "Zadajte počet kusov.")
    @Min(value = 1, message = "Počet kusov musí byť aspoň 1.")
    @Max(value = CartItemDto.MAX_QUANTITY, message = "Naraz môžete objednať najviac 20 kusov jednej pizze.")
    private Integer quantity = 1;

    // get a set metódy
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public Long getPizzaSizeId() { return pizzaSizeId; }
    public void setPizzaSizeId(Long pizzaSizeId) { this.pizzaSizeId = pizzaSizeId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
