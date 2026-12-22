package sk.ukf.pizzeria.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import sk.ukf.pizzeria.enums.PizzaBase;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "pizzas")
public class Pizza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "slug", nullable = false, unique = true, length = 120)
    private String slug;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "base", nullable = false, length = 10)
    private PizzaBase base = PizzaBase.TOMATO;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // relácie
    // veľkosti sú závislé od pizze -> kaskáda z rodiča na dieťa
    // Set: tá istá veľkosť nemôže byť pri pizze dvakrát a pri načítaní spolu
    // s ingredienciami a tagmi (@EntityGraph) nevznikajú duplicity ako pri List
    @OneToMany(mappedBy = "pizza", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("price ASC")
    private Set<PizzaSize> sizes = new LinkedHashSet<>();

    // Pizza je vlastník M:N vzťahov (definuje @JoinTable)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "pizza_ingredients",
            joinColumns = @JoinColumn(name = "pizza_id"),
            inverseJoinColumns = @JoinColumn(name = "ingredient_id")
    )
    private Set<Ingredient> ingredients = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "pizza_tags",
            joinColumns = @JoinColumn(name = "pizza_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();

    // get a set metódy
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public PizzaBase getBase() { return base; }
    public void setBase(PizzaBase base) { this.base = base; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
    public Set<PizzaSize> getSizes() { return sizes; }
    public void setSizes(Set<PizzaSize> sizes) { this.sizes = sizes; }
    public Set<Ingredient> getIngredients() { return ingredients; }
    public void setIngredients(Set<Ingredient> ingredients) { this.ingredients = ingredients; }
    public Set<Tag> getTags() { return tags; }
    public void setTags(Set<Tag> tags) { this.tags = tags; }

    // ďalšie metódy
    public void addSize(PizzaSize size) {
        sizes.add(size);
        size.setPizza(this);
    }

    // pizza je vegetariánska, ak sú vegetariánske všetky jej (aktívne) ingrediencie
    public boolean isVegetarian() {
        return ingredients.stream().filter(i -> !i.isDeleted()).allMatch(Ingredient::isVegetarian);
    }

    // vegánska musí mať navyše paradajkový (nie smotanový) základ
    public boolean isVegan() {
        return base == PizzaBase.TOMATO
                && ingredients.stream().filter(i -> !i.isDeleted()).allMatch(Ingredient::isVegan);
    }

    public boolean isDeleted() { return deletedAt != null; }
    public void softDelete() { this.deletedAt = LocalDateTime.now(); }
    public void restore() { this.deletedAt = null; }
}
