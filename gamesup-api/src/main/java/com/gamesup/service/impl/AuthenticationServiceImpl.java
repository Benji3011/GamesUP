package com.gamesup.service.impl;

import com.gamesup.dto.auth.AuthResponse;
import com.gamesup.dto.auth.LoginRequest;
import com.gamesup.dto.auth.RegisterRequest;
import com.gamesup.entity.User;
import com.gamesup.entity.UserRole;
import com.gamesup.entity.Wishlist;
import com.gamesup.exception.DuplicateResourceException;
import com.gamesup.mapper.UserMapper;
import com.gamesup.repository.UserRepository;
import com.gamesup.repository.WishlistRepository;
import com.gamesup.security.JwtTokenProvider;
import com.gamesup.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implémentation du service d'authentification.
 *
 * Principes SOLID appliqués:
 * - SRP: Responsabilité unique = authentification
 * - DIP: Dépend des abstractions (repositories, interfaces)
 * - OCP: Extensible (nouvelles méthodes d'auth) sans modification
 */
@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final WishlistRepository wishlistRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Un utilisateur existe déjà avec cet email");
        }

        // Créer l'utilisateur
        User user = userMapper.toEntity(request);
        user.setRole(UserRole.CLIENT); // Par défaut, nouvel utilisateur = CLIENT
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);

        // Créer une wishlist pour le nouvel utilisateur
        Wishlist wishlist = Wishlist.builder()
                .user(savedUser)
                .build();
        wishlistRepository.save(wishlist);

        // Générer le token JWT
        String token = jwtTokenProvider.generateTokenFromEmail(
                savedUser.getEmail(),
                savedUser.getId(),
                savedUser.getRole().name()
        );

        return buildAuthResponse(savedUser, token);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // Authentifier l'utilisateur
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Générer le token JWT
        String token = jwtTokenProvider.generateToken(authentication);

        // Récupérer l'utilisateur pour construire la réponse
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        return buildAuthResponse(user, token);
    }

    /**
     * Construit la réponse d'authentification.
     */
    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .build();
    }
}
