package com.gamesup.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Entité représentant le stock d'un jeu.
 * Gère la quantité disponible et réservée pour éviter la survente.
 */
@Entity
@Table(name = "inventories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @Builder.Default
    private Integer quantityAvailable = 0;

    @Column(nullable = false)
    @Builder.Default
    private Integer quantityReserved = 0;

    @UpdateTimestamp
    @Column
    private LocalDateTime lastRestockDate;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false, unique = true)
    private Game game;

    /**
     * Vérifie si la quantité demandée est disponible.
     * @param quantity Quantité demandée
     * @return true si disponible, false sinon
     */
    public boolean isAvailable(int quantity) {
        return (quantityAvailable - quantityReserved) >= quantity;
    }

    /**
     * Réserve une quantité de stock pour une commande en attente.
     * @param quantity Quantité à réserver
     * @throws IllegalStateException si la quantité n'est pas disponible
     */
    public void reserve(int quantity) {
        if (!isAvailable(quantity)) {
            throw new IllegalStateException("Stock insuffisant pour réserver " + quantity + " unités");
        }
        this.quantityReserved += quantity;
    }

    /**
     * Libère une quantité réservée (en cas d'annulation de commande).
     * @param quantity Quantité à libérer
     */
    public void release(int quantity) {
        this.quantityReserved = Math.max(0, this.quantityReserved - quantity);
    }

    /**
     * Confirme la vente en déduisant du stock disponible et en libérant la réservation.
     * @param quantity Quantité vendue
     */
    public void confirmSale(int quantity) {
        this.quantityAvailable -= quantity;
        this.quantityReserved = Math.max(0, this.quantityReserved - quantity);
    }

    /**
     * Réapprovisionne le stock.
     * @param quantity Quantité à ajouter
     */
    public void restock(int quantity) {
        this.quantityAvailable += quantity;
        this.lastRestockDate = LocalDateTime.now();
    }
}
