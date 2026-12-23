package sk.ukf.pizzeria.dto.pizza;

import jakarta.validation.constraints.*;
import sk.ukf.pizzeria.enums.PizzaBase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Formulár na vytvorenie a úpravu pizze vrátane veľkostí a cien.
 * Prázdna cena = pizza sa v tejto veľkosti nepredáva.
 */
public class PizzaForm {
    private Long id;
    private String slug;

    @NotBlank(message = "Názov pizze je povinný.")
    @Size(max = 100, message = "Názov pizze môže mať najviac 100 znakov.")
    private String name;

    @Size(max = 1000, message = "Popis môže mať najviac 1000 znakov.")
    private String description;

    @Size(max = 500, message = "URL obrázka môže mať najviac 500 znakov.")
    @Pattern(regexp = "^$|^(https?://|/images/)\\S+$",
             message = "Zadajte URL obrázka začínajúcu http(s):// alebo /images/.")
    private String imageUrl;

    @NotNull(message = "Základ pizze je povinný.")
    private PizzaBase base = PizzaBase.TOMATO;

    @DecimalMin(value = "0.50", message = "Cena musí byť aspoň 0,50 €.")
    @Digits(integer = 4, fraction = 2, message = "Cena môže mať najviac 2 desatinné miesta.")
    private BigDecimal smallPrice;

    @DecimalMin(value = "0.50", message = "Cena musí byť aspoň 0,50 €.")
    @Digits(integer = 4, fraction = 2, message = "Cena môže mať najviac 2 desatinné miesta.")
    private BigDecimal mediumPrice;

    @DecimalMin(value = "0.50", message = "Cena musí byť aspoň 0,50 €.")
    @Digits(integer = 4, fraction = 2, message = "Cena môže mať najviac 2 desatinné miesta.")
    private BigDecimal largePrice;

    private List<Long> ingredientIds = new ArrayList<>();
    private List<Long> tagIds = new ArrayList<>();

    // get a set metódy
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public PizzaBase getBase() { return base; }
    public void setBase(PizzaBase base) { this.base = base; }
    public BigDecimal getSmallPrice() { return smallPrice; }
    public void setSmallPrice(BigDecimal smallPrice) { this.smallPrice = smallPrice; }
    public BigDecimal getMediumPrice() { return mediumPrice; }
    public void setMediumPrice(BigDecimal mediumPrice) { this.mediumPrice = mediumPrice; }
    public BigDecimal getLargePrice() { return largePrice; }
    public void setLargePrice(BigDecimal largePrice) { this.largePrice = largePrice; }
    public List<Long> getIngredientIds() { return ingredientIds; }
    public void setIngredientIds(List<Long> ingredientIds) { this.ingredientIds = ingredientIds; }
    public List<Long> getTagIds() { return tagIds; }
    public void setTagIds(List<Long> tagIds) { this.tagIds = tagIds; }

    // vlastná metóda – možnosti pre <select>
    public PizzaBase[] getBaseOptions() {
        return PizzaBase.values();
    }
}
