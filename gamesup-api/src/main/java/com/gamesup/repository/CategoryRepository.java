package com.gamesup.repository;

import com.gamesup.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository pour l'entité Category.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Trouve une catégorie par son nom.
     * @param name Nom de la catégorie
     * @return Optional contenant la catégorie si trouvée
     */
    Optional<Category> findByName(String name);

    /**
     * Vérifie si une catégorie existe par son nom.
     * @param name Nom de la catégorie
     * @return true si existe
     */
    boolean existsByName(String name);
}
