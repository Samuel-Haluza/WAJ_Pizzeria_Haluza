package sk.ukf.pizzeria.dto.pizza;

import sk.ukf.pizzeria.dto.ingredient.IngredientDto;
import sk.ukf.pizzeria.entity.Pizza;
import sk.ukf.pizzeria.enums.PizzaBase;

import java.util.Comparator;
import java.util.List;

/** Detail pizze: karta + základ a ingrediencie. */
public class PizzaDetailDto extends PizzaCardDto {
    private PizzaBase base;
    private List<IngredientDto> ingredients;

    public PizzaDetailDto(PizzaCardDto card, PizzaBase base, List<IngredientDto> ingredients) {
        super(card.getId(), card.getSlug(), card.getName(), card.getDescription(), card.getImageUrl(),
              card.isVegetarian(), card.isVegan(), card.isDeleted(), card.getTagNames(), card.getSizes());
        this.base = base;
        this.ingredients = ingredients;
    }

    public static PizzaDetailDto from(Pizza p) {
        List<IngredientDto> ingredients = p.getIngredients().stream()
                .filter(i -> !i.isDeleted())
                .sorted(Comparator.comparing(i -> i.getName(), PizzaCardDto.SLOVAK_ORDER))
                .map(IngredientDto::from).toList();

        return new PizzaDetailDto(PizzaCardDto.from(p), p.getBase(), ingredients);
    }

    // get a set metódy
    public PizzaBase getBase() { return base; }
    public void setBase(PizzaBase base) { this.base = base; }
    public List<IngredientDto> getIngredients() { return ingredients; }
    public void setIngredients(List<IngredientDto> ingredients) { this.ingredients = ingredients; }
}
