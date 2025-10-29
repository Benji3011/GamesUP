package com.gamesup.dto.auth;

import com.gamesup.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour la réponse d'authentification (login/register).
 * Contient le token JWT et les informations de l'utilisateur.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String type = "Bearer"; // Type de token
    private Long userId;
    private String email;
    private String firstName;
    private String lastName;
    private UserRole role;
}
