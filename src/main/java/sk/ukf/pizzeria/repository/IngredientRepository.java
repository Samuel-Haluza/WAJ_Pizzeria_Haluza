package sk.ukf.pizzeria.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.pizzeria.entity.Ingredient;

import java.util.List;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    List<Ingredient> findAllByDeletedAtIsNullOrderByNameAsc();          // výber vo formulári pizze

    @EntityGraph(attributePaths = "pizzas")
    List<Ingredient> findAllByOrderByNameAsc();                         // správa – aj vyradené

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);       // úprava – názov nesmie mať iná ingrediencia
}
