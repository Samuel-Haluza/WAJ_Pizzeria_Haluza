package sk.ukf.pizzeria.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.pizzeria.entity.PizzaSize;

import java.util.Optional;

public interface PizzaSizeRepository extends JpaRepository<PizzaSize, Long> {

    // do košíka sa dá pridať iba aktívna veľkosť aktívnej pizze
    @EntityGraph(attributePaths = "pizza")
    Optional<PizzaSize> findByIdAndDeletedAtIsNullAndPizzaDeletedAtIsNull(Long id);
}
