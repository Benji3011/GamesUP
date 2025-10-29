package com.gamesup.service;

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
import com.gamesup.service.impl.AuthenticationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitaires pour AuthenticationServiceImpl.
 *
 * Démontre :
 * - Tests unitaires avec mocks (Mockito)
 * - Isolation des dépendances
 * - Couverture des cas nominaux et d'erreur
 * - Respect du principe DIP (testabilité via injection)
 */
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private WishlistRepository wishlistRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;

    @BeforeEach
    void setUp() {
        registerRequest = RegisterRequest.builder()
                .email("test@example.com")
                .password("password123")
                .firstName("John")
                .lastName("Doe")
                .build();

        loginRequest = LoginRequest.builder()
                .email("test@example.com")
                .password("password123")
                .build();

        user = User.builder()
                .id(1L)
                .email("test@example.com")
                .password("encodedPassword")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.CLIENT)
                .build();
    }

    @Test
    void register_shouldCreateUserSuccessfully() {
        // Given
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(userMapper.toEntity(registerRequest)).thenReturn(user);
        when(passwordEncoder.encode(registerRequest.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(wishlistRepository.save(any(Wishlist.class))).thenReturn(new Wishlist());
        when(jwtTokenProvider.generateTokenFromEmail(anyString(), anyLong(), anyString()))
                .thenReturn("jwt-token");

        // When
        AuthResponse response = authenticationService.register(registerRequest);

        // Then
        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals(user.getId(), response.getUserId());
        assertEquals(user.getEmail(), response.getEmail());
        assertEquals(user.getFirstName(), response.getFirstName());
        assertEquals(user.getLastName(), response.getLastName());
        assertEquals(UserRole.CLIENT, response.getRole());

        // Vérifications des interactions
        verify(userRepository).existsByEmail(registerRequest.getEmail());
        verify(userRepository).save(any(User.class));
        verify(wishlistRepository).save(any(Wishlist.class));
        verify(passwordEncoder).encode(registerRequest.getPassword());
    }

    @Test
    void register_shouldThrowException_whenEmailAlreadyExists() {
        // Given
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(true);

        // When & Then
        assertThrows(DuplicateResourceException.class, () -> {
            authenticationService.register(registerRequest);
        });

        // Vérifier qu'aucun utilisateur n'a été sauvegardé
        verify(userRepository, never()).save(any(User.class));
        verify(wishlistRepository, never()).save(any(Wishlist.class));
    }

    @Test
    void login_shouldAuthenticateSuccessfully() {
        // Given
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtTokenProvider.generateToken(authentication)).thenReturn("jwt-token");
        when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.of(user));

        // When
        AuthResponse response = authenticationService.login(loginRequest);

        // Then
        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals(user.getId(), response.getUserId());
        assertEquals(user.getEmail(), response.getEmail());

        // Vérifications
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtTokenProvider).generateToken(authentication);
        verify(userRepository).findByEmail(loginRequest.getEmail());
    }

    @Test
    @DisplayName("Login - Échec si utilisateur non trouvé")
    void login_shouldThrowException_whenUserNotFound() {
        // Given
        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(userRepository.findByEmail(loginRequest.getEmail())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            authenticationService.login(loginRequest);
        });
    }

    @Test
    @DisplayName("Register - Vérification du rôle CLIENT par défaut")
    void register_shouldAssignClientRoleByDefault() {
        // Given
        when(userRepository.existsByEmail(registerRequest.getEmail())).thenReturn(false);
        when(userMapper.toEntity(registerRequest)).thenReturn(user);
        when(passwordEncoder.encode(any())).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            assertEquals(UserRole.CLIENT, savedUser.getRole());
            return savedUser;
        });
        when(wishlistRepository.save(any())).thenReturn(new Wishlist());
        when(jwtTokenProvider.generateTokenFromEmail(anyString(), anyLong(), anyString()))
                .thenReturn("token");

        // When
        authenticationService.register(registerRequest);

        // Then
        verify(userRepository).save(argThat(u -> u.getRole() == UserRole.CLIENT));
    }

    @Test
    @DisplayName("Register - Vérification de l'encodage du mot de passe")
    void register_shouldEncodePassword() {
        // Given
        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(userMapper.toEntity(any())).thenReturn(user);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        when(userRepository.save(any())).thenReturn(user);
        when(wishlistRepository.save(any())).thenReturn(new Wishlist());
        when(jwtTokenProvider.generateTokenFromEmail(any(), anyLong(), any())).thenReturn("token");

        // When
        authenticationService.register(registerRequest);

        // Then
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(argThat(u -> "encodedPassword".equals(u.getPassword())));
    }
}
