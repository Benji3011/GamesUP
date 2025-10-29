package com.gamesup.service;

import com.gamesup.dto.auth.AuthResponse;
import com.gamesup.dto.auth.LoginRequest;
import com.gamesup.dto.auth.RegisterRequest;

/**
 * Interface du service d'authentification.
 *
 * Principe SOLID: Interface Segregation Principle
 * - Interface spécifique à l'authentification, pas de méthodes inutiles
 */
public interface AuthenticationService {

    /**
     * Enregistre un nouvel utilisateur.
     *
     * @param request Données d'inscription
     * @return Réponse d'authentification avec JWT
     */
    AuthResponse register(RegisterRequest request);

    /**
     * Authentifie un utilisateur existant.
     *
     * @param request Identifiants de connexion
     * @return Réponse d'authentification avec JWT
     */
    AuthResponse login(LoginRequest request);
}
