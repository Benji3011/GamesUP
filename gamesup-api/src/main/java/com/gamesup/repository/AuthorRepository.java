package com.gamesup.repository;

import com.gamesup.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité Author.
 */
@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    /**
     * Trouve un auteur par son nom.
     * @param name Nom de l'auteur
     * @return Optional contenant l'auteur si trouvé
     */
    Optional<Author> findByName(String name);

    /**
     * Recherche des auteurs par nom (insensible à la casse).
     * @param name Nom ou partie du nom
     * @return Liste des auteurs correspondants
     */
    @Query("SELECT a FROM Author a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Author> searchByName(String name);
}
