package com.gamesup.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Entité représentant une ligne de commande.
 * Chaque ligne correspond à un jeu acheté avec sa quantité et son prix au moment de l'achat.
 */
@Entity
@Table(name = "purchase_lines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice; // Prix unitaire au moment de l'achat (historique)

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice; // Prix total = unitPrice * quantity

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_id", nullable = false)
    private Purchase purchase;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    /**
     * Calcule et met à jour le prix total en fonction de la quantité et du prix unitaire.
     */
    @PrePersist
    @PreUpdate
    public void calculateTotalPrice() {
        if (this.unitPrice != null && this.quantity != null) {
            this.totalPrice = this.unitPrice.multiply(BigDecimal.valueOf(this.quantity));
        }
    }
}
