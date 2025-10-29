package com.gamesup.repository;

import com.gamesup.entity.User;
import com.gamesup.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité User.
 * Fournit les opérations CRUD et des requêtes personnalisées pour les utilisateurs.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Trouve un utilisateur par son email.
     * Utilisé principalement pour l'authentification.
     * @param email Email de l'utilisateur
     * @return Optional contenant l'utilisateur si trouvé
     */
    Optional<User> findByEmail(String email);

    /**
     * Vérifie si un email existe déjà dans la base.
     * Utilisé pour éviter les doublons lors de l'inscription.
     * @param email Email à vérifier
     * @return true si l'email existe déjà
     */
    boolean existsByEmail(String email);

    /**
     * Trouve tous les utilisateurs par rôle.
     * @param role Rôle recherché
     * @return Liste des utilisateurs ayant ce rôle
     */
    List<User> findByRole(UserRole role);

    /**
     * Recherche des utilisateurs par nom ou prénom (insensible à la casse).
     * @param firstName Prénom
     * @param lastName Nom
     * @return Liste des utilisateurs correspondants
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%', :firstName, '%')) " +
           "OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :lastName, '%'))")
    List<User> searchByName(String firstName, String lastName);
}
