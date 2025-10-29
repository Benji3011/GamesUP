package com.gamesup.entity;

/**
 * Énumération des statuts possibles d'une commande.
 * Cycle de vie d'une commande : PENDING -> PAID -> SHIPPED -> DELIVERED
 * Une commande peut être CANCELLED à tout moment avant DELIVERED
 */
public enum PurchaseStatus {
    PENDING,    // En attente de paiement
    PAID,       // Payée, en attente d'expédition
    SHIPPED,    // Expédiée
    DELIVERED,  // Livrée
    CANCELLED   // Annulée
}
