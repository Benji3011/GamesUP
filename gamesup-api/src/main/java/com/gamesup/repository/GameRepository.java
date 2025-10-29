package com.gamesup.repository;

import com.gamesup.entity.Game;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repository pour l'entité Game.
 * Fournit des méthodes de recherche avancées pour les jeux.
 */
@Repository
public interface GameRepository extends JpaRepository<Game, Long> {

    /**
     * Recherche des jeux par nom (insensible à la casse).
     * @param name Nom ou partie du nom à rechercher
     * @param pageable Pagination
     * @return Page de jeux correspondants
     */
    @Query("SELECT g FROM Game g WHERE LOWER(g.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<Game> searchByName(@Param("name") String name, Pageable pageable);

    /**
     * Recherche globale dans le nom et la description.
     * @param query Terme de recherche
     * @param pageable Pagination
     * @return Page de jeux correspondants
     */
    @Query("SELECT g FROM Game g WHERE LOWER(g.name) LIKE LOWER(CONCAT('%', :query, '%')) " +
           "OR LOWER(g.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Game> searchByNameOrDescription(@Param("query") String query, Pageable pageable);

    /**
     * Trouve les jeux par catégorie.
     * @param categoryId ID de la catégorie
     * @param pageable Pagination
     * @return Page de jeux de cette catégorie
     */
    @Query("SELECT g FROM Game g WHERE g.category.id = :categoryId")
    Page<Game> findByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);

    /**
     * Trouve les jeux par éditeur.
     * @param publisherId ID de l'éditeur
     * @param pageable Pagination
     * @return Page de jeux de cet éditeur
     */
    @Query("SELECT g FROM Game g WHERE g.publisher.id = :publisherId")
    Page<Game> findByPublisherId(@Param("publisherId") Long publisherId, Pageable pageable);

    /**
     * Trouve les jeux par auteur.
     * @param authorId ID de l'auteur
     * @return Liste des jeux de cet auteur
     */
    @Query("SELECT g FROM Game g JOIN g.authors a WHERE a.id = :authorId")
    List<Game> findByAuthorId(@Param("authorId") Long authorId);

    /**
     * Trouve les jeux dans une fourchette de prix.
     * @param minPrice Prix minimum
     * @param maxPrice Prix maximum
     * @param pageable Pagination
     * @return Page de jeux dans cette fourchette
     */
    Page<Game> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    /**
     * Trouve les jeux adaptés à un nombre de joueurs.
     * @param playerCount Nombre de joueurs
     * @param pageable Pagination
     * @return Page de jeux compatibles
     */
    @Query("SELECT g FROM Game g WHERE g.minPlayers <= :playerCount AND g.maxPlayers >= :playerCount")
    Page<Game> findByPlayerCount(@Param("playerCount") Integer playerCount, Pageable pageable);

    /**
     * Trouve les jeux par âge minimum.
     * @param age Âge
     * @param pageable Pagination
     * @return Page de jeux adaptés à cet âge
     */
    Page<Game> findByMinAgeLessThanEqual(Integer age, Pageable pageable);

    /**
     * Trouve les jeux les mieux notés.
     * @param pageable Pagination
     * @return Page de jeux triés par note moyenne
     */
    @Query("SELECT g FROM Game g LEFT JOIN g.reviews r GROUP BY g ORDER BY AVG(r.rating) DESC")
    Page<Game> findTopRatedGames(Pageable pageable);

    /**
     * Trouve les jeux récemment ajoutés.
     * @param pageable Pagination
     * @return Page de jeux récents
     */
    Page<Game> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
