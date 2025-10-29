package com.gamesup.repository;

import com.gamesup.entity.User;
import com.gamesup.entity.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'intégration pour UserRepository.
 *
 * Démontre :
 * - Tests d'intégration avec base H2
 * - @DataJpaTest pour contexte JPA allégé
 * - TestEntityManager pour contrôle du contexte de persistance
 * - Tests des requêtes personnalisées
 */
@DataJpaTest
@DisplayName("Tests d'intégration - UserRepository")
@org.springframework.test.context.ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        user1 = User.builder()
                .email("client@example.com")
                .password("password")
                .firstName("John")
                .lastName("Doe")
                .role(UserRole.CLIENT)
                .build();

        user2 = User.builder()
                .email("admin@example.com")
                .password("password")
                .firstName("Jane")
                .lastName("Smith")
                .role(UserRole.ADMIN)
                .build();
    }

    @Test
    @DisplayName("findByEmail - Trouve l'utilisateur par email")
    void findByEmail_shouldReturnUser_whenEmailExists() {
        // Given
        entityManager.persist(user1);
        entityManager.flush();

        // When
        Optional<User> found = userRepository.findByEmail("client@example.com");

        // Then
        assertTrue(found.isPresent());
        assertEquals(user1.getEmail(), found.get().getEmail());
        assertEquals(user1.getFirstName(), found.get().getFirstName());
    }

    @Test
    @DisplayName("findByEmail - Retourne vide si email n'existe pas")
    void findByEmail_shouldReturnEmpty_whenEmailNotExists() {
        // When
        Optional<User> found = userRepository.findByEmail("nonexistent@example.com");

        // Then
        assertFalse(found.isPresent());
    }

    @Test
    @DisplayName("existsByEmail - Retourne true si email existe")
    void existsByEmail_shouldReturnTrue_whenEmailExists() {
        // Given
        entityManager.persist(user1);
        entityManager.flush();

        // When
        boolean exists = userRepository.existsByEmail("client@example.com");

        // Then
        assertTrue(exists);
    }

    @Test
    @DisplayName("existsByEmail - Retourne false si email n'existe pas")
    void existsByEmail_shouldReturnFalse_whenEmailNotExists() {
        // When
        boolean exists = userRepository.existsByEmail("nonexistent@example.com");

        // Then
        assertFalse(exists);
    }

    @Test
    @DisplayName("findByRole - Trouve les utilisateurs par rôle")
    void findByRole_shouldReturnUsersWithRole() {
        // Given
        entityManager.persist(user1);
        entityManager.persist(user2);
        entityManager.flush();

        // When
        List<User> clients = userRepository.findByRole(UserRole.CLIENT);
        List<User> admins = userRepository.findByRole(UserRole.ADMIN);

        // Then
        assertEquals(1, clients.size());
        assertEquals("client@example.com", clients.get(0).getEmail());

        assertEquals(1, admins.size());
        assertEquals("admin@example.com", admins.get(0).getEmail());
    }

    @Test
    @DisplayName("save - Persiste correctement un utilisateur")
    void save_shouldPersistUser() {
        // When
        User saved = userRepository.save(user1);

        // Then
        assertNotNull(saved.getId());
        assertEquals(user1.getEmail(), saved.getEmail());

        // Vérifier la persistance en base
        User found = entityManager.find(User.class, saved.getId());
        assertNotNull(found);
        assertEquals(user1.getEmail(), found.getEmail());
    }

    @Test
    @DisplayName("delete - Supprime correctement un utilisateur")
    void delete_shouldRemoveUser() {
        // Given
        entityManager.persist(user1);
        entityManager.flush();
        Long userId = user1.getId();

        // When
        userRepository.delete(user1);
        entityManager.flush();

        // Then
        User found = entityManager.find(User.class, userId);
        assertNull(found);
    }

    @Test
    @DisplayName("Email doit être unique")
    void save_shouldFailForDuplicateEmail() {
        // Given
        entityManager.persist(user1);
        entityManager.flush();

        User duplicate = User.builder()
                .email("client@example.com") // Même email
                .password("other")
                .firstName("Other")
                .lastName("User")
                .role(UserRole.CLIENT)
                .build();

        // When & Then
        assertThrows(Exception.class, () -> {
            userRepository.save(duplicate);
            entityManager.flush();
        });
    }
}
