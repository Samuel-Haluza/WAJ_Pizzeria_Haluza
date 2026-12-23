package sk.ukf.pizzeria.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sk.ukf.pizzeria.entity.Pizza;

import java.util.List;
import java.util.Optional;

public interface PizzaRepository extends JpaRepository<Pizza, Long> {

    // VYHĽADÁVANIE PONUKY: podľa časti názvu a/alebo tagu, iba nevyradené pizze
    @EntityGraph(attributePaths = {"sizes", "tags", "ingredients"})
    @Query("SELECT DISTINCT p FROM Pizza p LEFT JOIN p.tags t " +
           "WHERE p.deletedAt IS NULL " +
           "AND (:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
           "AND (:tagId IS NULL OR t.id = :tagId) " +
           "ORDER BY p.name ASC")
    List<Pizza> searchMenu(@Param("name") String name, @Param("tagId") Long tagId);

    // detail pizze v ponuke podľa slugu (vyradená pizza sa nezobrazí)
    @EntityGraph(attributePaths = {"sizes", "ingredients", "tags"})
    Optional<Pizza> findBySlugAndDeletedAtIsNull(String slug);

    // správa ponuky – aj vyradené pizze
    @EntityGraph(attributePaths = {"sizes", "ingredients", "tags"})
    Optional<Pizza> findBySlug(String slug);

    @EntityGraph(attributePaths = {"sizes", "tags", "ingredients"})
    List<Pizza> findAllByOrderByNameAsc();

    boolean existsBySlug(String slug);                                  // jedinečný slug pri vytváraní
}
