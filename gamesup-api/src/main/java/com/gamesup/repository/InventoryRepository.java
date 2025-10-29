package com.gamesup.repository;

import com.gamesup.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité Inventory.
 */
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    /**
     * Trouve l'inventaire d'un jeu.
     * @param gameId ID du jeu
     * @return Optional contenant l'inventaire si trouvé
     */
    @Query("SELECT i FROM Inventory i WHERE i.game.id = :gameId")
    Optional<Inventory> findByGameId(Long gameId);

    /**
     * Trouve les jeux en rupture de stock (quantité disponible <= quantité réservée).
     * @return Liste des inventaires en rupture
     */
    @Query("SELECT i FROM Inventory i WHERE (i.quantityAvailable - i.quantityReserved) <= 0")
    List<Inventory> findOutOfStock();

    /**
     * Trouve les jeux avec stock faible (quantité disponible - réservée <= seuil).
     * @param threshold Seuil de stock faible
     * @return Liste des inventaires avec stock faible
     */
    @Query("SELECT i FROM Inventory i WHERE (i.quantityAvailable - i.quantityReserved) > 0 AND (i.quantityAvailable - i.quantityReserved) <= :threshold")
    List<Inventory> findLowStock(Integer threshold);
}
