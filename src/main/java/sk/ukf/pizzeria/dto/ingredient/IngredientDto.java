package sk.ukf.pizzeria.dto.ingredient;

import sk.ukf.pizzeria.entity.Ingredient;

public class IngredientDto {
    private Long id;
    private String name;
    private boolean vegetarian, vegan, deleted;
    private int pizzaCount;

    public IngredientDto(Long id, String name, boolean vegetarian, boolean vegan, boolean deleted, int pizzaCount) {
        this.id = id; this.name = name; this.vegetarian = vegetarian; this.vegan = vegan;
        this.deleted = deleted; this.pizzaCount = pizzaCount;
    }

    public static IngredientDto from(Ingredient i) {
        return new IngredientDto(i.getId(), i.getName(), i.isVegetarian(), i.isVegan(), i.isDeleted(), 0);
    }

    // pre správu: aj počet pízz, v ktorých sa ingrediencia používa
    public static IngredientDto withUsage(Ingredient i) {
        return new IngredientDto(i.getId(), i.getName(), i.isVegetarian(), i.isVegan(), i.isDeleted(), i.getPizzas().size());
    }

    // get a set metódy
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public boolean isVegetarian() { return vegetarian; }
    public void setVegetarian(boolean vegetarian) { this.vegetarian = vegetarian; }
    public boolean isVegan() { return vegan; }
    public void setVegan(boolean vegan) { this.vegan = vegan; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
    public int getPizzaCount() { return pizzaCount; }
    public void setPizzaCount(int pizzaCount) { this.pizzaCount = pizzaCount; }
}
