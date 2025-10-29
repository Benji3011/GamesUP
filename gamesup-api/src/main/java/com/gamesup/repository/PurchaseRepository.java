package com.gamesup.repository;

import com.gamesup.entity.Purchase;
import com.gamesup.entity.PurchaseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité Purchase.
 */
@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    /**
     * Trouve une commande par son numéro.
     * @param orderNumber Numéro de commande
     * @return Optional contenant la commande si trouvée
     */
    Optional<Purchase> findByOrderNumber(String orderNumber);

    /**
     * Trouve toutes les commandes d'un utilisateur.
     * @param userId ID de l'utilisateur
     * @param pageable Pagination
     * @return Page des commandes de l'utilisateur
     */
    @Query("SELECT p FROM Purchase p WHERE p.user.id = :userId ORDER BY p.purchaseDate DESC")
    Page<Purchase> findByUserId(Long userId, Pageable pageable);

    /**
     * Trouve toutes les commandes d'un utilisateur (sans pagination).
     * @param userId ID de l'utilisateur
     * @return Liste des commandes de l'utilisateur
     */
    @Query("SELECT p FROM Purchase p WHERE p.user.id = :userId ORDER BY p.purchaseDate DESC")
    List<Purchase> findAllByUserId(Long userId);

    /**
     * Trouve les commandes par statut.
     * @param status Statut recherché
     * @param pageable Pagination
     * @return Page des commandes ayant ce statut
     */
    Page<Purchase> findByStatus(PurchaseStatus status, Pageable pageable);

    /**
     * Trouve les commandes d'un utilisateur par statut.
     * @param userId ID de l'utilisateur
     * @param status Statut
     * @return Liste des commandes
     */
    @Query("SELECT p FROM Purchase p WHERE p.user.id = :userId AND p.status = :status")
    List<Purchase> findByUserIdAndStatus(Long userId, PurchaseStatus status);

    /**
     * Trouve les commandes dans une période donnée.
     * @param startDate Date de début
     * @param endDate Date de fin
     * @param pageable Pagination
     * @return Page des commandes dans cette période
     */
    Page<Purchase> findByPurchaseDateBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * Compte le nombre de commandes d'un utilisateur.
     * @param userId ID de l'utilisateur
     * @return Nombre de commandes
     */
    @Query("SELECT COUNT(p) FROM Purchase p WHERE p.user.id = :userId")
    Long countByUserId(Long userId);
}
