package com.gamesup.repository;

import com.gamesup.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository pour l'entité Wishlist.
 */
@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    /**
     * Trouve la wishlist d'un utilisateur.
     * @param userId ID de l'utilisateur
     * @return Optional contenant la wishlist si trouvée
     */
    @Query("SELECT w FROM Wishlist w LEFT JOIN FETCH w.games WHERE w.user.id = :userId")
    Optional<Wishlist> findByUserId(Long userId);

    /**
     * Vérifie si une wishlist existe pour un utilisateur.
     * @param userId ID de l'utilisateur
     * @return true si existe
     */
    @Query("SELECT CASE WHEN COUNT(w) > 0 THEN true ELSE false END FROM Wishlist w WHERE w.user.id = :userId")
    boolean existsByUserId(Long userId);
}
