package com.gamesup.repository;

import com.gamesup.entity.Publisher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository pour l'entité Publisher.
 */
@Repository
public interface PublisherRepository extends JpaRepository<Publisher, Long> {

    /**
     * Trouve un éditeur par son nom.
     * @param name Nom de l'éditeur
     * @return Optional contenant l'éditeur si trouvé
     */
    Optional<Publisher> findByName(String name);

    /**
     * Vérifie si un éditeur existe par son nom.
     * @param name Nom de l'éditeur
     * @return true si existe
     */
    boolean existsByName(String name);
}
