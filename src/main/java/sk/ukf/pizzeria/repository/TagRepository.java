package sk.ukf.pizzeria.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.pizzeria.entity.Tag;

import java.util.List;

public interface TagRepository extends JpaRepository<Tag, Long> {

    List<Tag> findAllByDeletedAtIsNullOrderByNameAsc();                 // filter v ponuke, formulár pizze

    @EntityGraph(attributePaths = "pizzas")
    List<Tag> findAllByOrderByNameAsc();                                // správa – aj vyradené

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
