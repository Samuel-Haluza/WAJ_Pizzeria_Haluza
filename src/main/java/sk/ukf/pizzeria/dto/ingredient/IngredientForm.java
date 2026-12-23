package sk.ukf.pizzeria.dto.ingredient;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class IngredientForm {
    private Long id;

    @NotBlank(message = "Názov ingrediencie je povinný.")
    @Size(max = 60, message = "Názov ingrediencie môže mať najviac 60 znakov.")
    private String name;

    private boolean vegetarian;
    private boolean vegan;

    // get a set metódy
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public boolean isVegetarian() { return vegetarian; }
    public void setVegetarian(boolean vegetarian) { this.vegetarian = vegetarian; }
    public boolean isVegan() { return vegan; }
    public void setVegan(boolean vegan) { this.vegan = vegan; }
}
