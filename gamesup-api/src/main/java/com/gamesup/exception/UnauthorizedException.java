package com.gamesup.exception;

/**
 * Exception levée lors d'une tentative d'accès non autorisé à une ressource.
 * Correspond généralement à un code HTTP 403 (Forbidden).
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException() {
        super("Vous n'êtes pas autorisé(e) à accéder à cette ressource");
    }
}
