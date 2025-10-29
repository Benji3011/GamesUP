package com.gamesup.repository;

import com.gamesup.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité Review.
 */
@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    /**
     * Trouve tous les avis d'un jeu.
     * @param gameId ID du jeu
     * @param pageable Pagination
     * @return Page des avis du jeu
     */
    @Query("SELECT r FROM Review r WHERE r.game.id = :gameId ORDER BY r.createdAt DESC")
    Page<Review> findByGameId(Long gameId, Pageable pageable);

    /**
     * Trouve tous les avis d'un utilisateur.
     * @param userId ID de l'utilisateur
     * @return Liste des avis de l'utilisateur
     */
    @Query("SELECT r FROM Review r WHERE r.user.id = :userId ORDER BY r.createdAt DESC")
    List<Review> findByUserId(Long userId);

    /**
     * Trouve un avis spécifique d'un utilisateur sur un jeu.
     * @param userId ID de l'utilisateur
     * @param gameId ID du jeu
     * @return Optional contenant l'avis si trouvé
     */
    @Query("SELECT r FROM Review r WHERE r.user.id = :userId AND r.game.id = :gameId")
    Optional<Review> findByUserIdAndGameId(Long userId, Long gameId);

    /**
     * Vérifie si un utilisateur a déjà donné un avis sur un jeu.
     * @param userId ID de l'utilisateur
     * @param gameId ID du jeu
     * @return true si un avis existe
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Review r WHERE r.user.id = :userId AND r.game.id = :gameId")
    boolean existsByUserIdAndGameId(Long userId, Long gameId);

    /**
     * Calcule la note moyenne d'un jeu.
     * @param gameId ID du jeu
     * @return Note moyenne
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.game.id = :gameId")
    Double getAverageRatingByGameId(Long gameId);
}
