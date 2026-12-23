package sk.ukf.pizzeria.dto.tag;

import sk.ukf.pizzeria.entity.Tag;

public class TagDto {
    private Long id;
    private String name;
    private boolean deleted;
    private int pizzaCount;

    public TagDto(Long id, String name, boolean deleted, int pizzaCount) {
        this.id = id; this.name = name; this.deleted = deleted; this.pizzaCount = pizzaCount;
    }

    public static TagDto from(Tag t) {
        return new TagDto(t.getId(), t.getName(), t.isDeleted(), 0);
    }

    public static TagDto withUsage(Tag t) {
        return new TagDto(t.getId(), t.getName(), t.isDeleted(), t.getPizzas().size());
    }

    // get a set metódy
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
    public int getPizzaCount() { return pizzaCount; }
    public void setPizzaCount(int pizzaCount) { this.pizzaCount = pizzaCount; }
}
