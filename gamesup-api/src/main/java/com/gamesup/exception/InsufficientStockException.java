package com.gamesup.exception;

/**
 * Exception levée lorsqu'il n'y a pas assez de stock pour une commande.
 * Correspond généralement à un code HTTP 400 (Bad Request).
 */
public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String message) {
        super(message);
    }

    public InsufficientStockException(Long gameId, Integer requested, Integer available) {
        super(String.format("Stock insuffisant pour le jeu (ID: %d). Demandé: %d, Disponible: %d",
                gameId, requested, available));
    }
}
