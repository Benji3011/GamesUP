package com.gamesup.controller;

import com.gamesup.dto.auth.AuthResponse;
import com.gamesup.dto.auth.LoginRequest;
import com.gamesup.dto.auth.RegisterRequest;
import com.gamesup.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Contrôleur REST pour l'authentification.
 *
 * Endpoints :
 * - POST /api/auth/register : Inscription d'un nouvel utilisateur
 * - POST /api/auth/login : Authentification
 *
 * Principes appliqués :
 * - SRP : Responsabilité unique = gestion des requêtes HTTP d'authentification
 * - DIP : Dépend de l'abstraction AuthenticationService
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    /**
     * Inscription d'un nouvel utilisateur.
     *
     * @param request Données d'inscription (email, password, firstName, lastName)
     * @return JWT token et informations utilisateur
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authenticationService.register(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Authentification d'un utilisateur existant.
     *
     * @param request Credentials (email, password)
     * @return JWT token et informations utilisateur
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authenticationService.login(request);
        return ResponseEntity.ok(response);
    }
}
