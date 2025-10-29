package com.gamesup.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entité représentant une commande (purchase/order).
 * Contient les lignes de commande et gère le cycle de vie de la commande.
 */
@Entity
@Table(name = "purchases")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String orderNumber; // Numéro de commande unique

    @Column(nullable = false)
    private LocalDateTime purchaseDate;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PurchaseStatus status = PurchaseStatus.PENDING;

    @Column(nullable = false, length = 500)
    private String shippingAddress;

    @Column(nullable = false, length = 500)
    private String billingAddress;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "purchase", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PurchaseLine> purchaseLines = new ArrayList<>();

    /**
     * Génère un numéro de commande unique lors de la création.
     */
    @PrePersist
    public void generateOrderNumber() {
        if (this.orderNumber == null) {
            this.orderNumber = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
        if (this.purchaseDate == null) {
            this.purchaseDate = LocalDateTime.now();
        }
    }

    /**
     * Ajoute une ligne de commande et maintient la cohérence bidirectionnelle.
     * @param purchaseLine Ligne à ajouter
     */
    public void addPurchaseLine(PurchaseLine purchaseLine) {
        purchaseLines.add(purchaseLine);
        purchaseLine.setPurchase(this);
    }

    /**
     * Calcule le montant total de la commande basé sur les lignes.
     * @return Montant total calculé
     */
    public BigDecimal calculateTotalAmount() {
        return purchaseLines.stream()
                .map(PurchaseLine::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Met à jour le montant total en recalculant depuis les lignes.
     */
    public void updateTotalAmount() {
        this.totalAmount = calculateTotalAmount();
    }

    /**
     * Vérifie si la commande peut être annulée.
     * @return true si annulable, false sinon
     */
    public boolean isCancellable() {
        return status != PurchaseStatus.DELIVERED && status != PurchaseStatus.CANCELLED;
    }

    /**
     * Annule la commande si possible.
     * @throws IllegalStateException si la commande n'est pas annulable
     */
    public void cancel() {
        if (!isCancellable()) {
            throw new IllegalStateException("La commande ne peut pas être annulée (statut: " + status + ")");
        }
        this.status = PurchaseStatus.CANCELLED;
    }
}
