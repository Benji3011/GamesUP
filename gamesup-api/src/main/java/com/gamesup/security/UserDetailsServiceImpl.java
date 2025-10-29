package com.gamesup.security;

import com.gamesup.entity.User;
import com.gamesup.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service pour charger les détails de l'utilisateur pour Spring Security.
 *
 * Principe SOLID: Dependency Inversion Principle
 * - Dépend de l'abstraction UserRepository, pas d'une implémentation
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Charge un utilisateur par son email (username).
     *
     * @param email Email de l'utilisateur
     * @return UserDetails
     * @throws UsernameNotFoundException si utilisateur non trouvé
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Utilisateur non trouvé avec l'email: " + email)
                );

        return UserDetailsImpl.build(user);
    }

    /**
     * Charge un utilisateur par son ID.
     *
     * @param userId ID de l'utilisateur
     * @return UserDetails
     * @throws UsernameNotFoundException si utilisateur non trouvé
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserById(Long userId) throws UsernameNotFoundException {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Utilisateur non trouvé avec l'ID: " + userId)
                );

        return UserDetailsImpl.build(user);
    }
}
