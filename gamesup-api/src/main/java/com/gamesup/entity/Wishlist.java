package com.gamesup.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entité représentant la liste de souhaits d'un utilisateur.
 * Chaque utilisateur possède une seule wishlist contenant plusieurs jeux.
 */
@Entity
@Table(name = "wishlists")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wishlist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @ManyToMany
    @JoinTable(
        name = "wishlist_games",
        joinColumns = @JoinColumn(name = "wishlist_id"),
        inverseJoinColumns = @JoinColumn(name = "game_id")
    )
    @Builder.Default
    private List<Game> games = new ArrayList<>();

    /**
     * Ajoute un jeu à la wishlist.
     * @param game Jeu à ajouter
     */
    public void addGame(Game game) {
        if (!games.contains(game)) {
            games.add(game);
        }
    }

    /**
     * Retire un jeu de la wishlist.
     * @param game Jeu à retirer
     */
    public void removeGame(Game game) {
        games.remove(game);
    }

    /**
     * Vérifie si un jeu est dans la wishlist.
     * @param game Jeu à vérifier
     * @return true si présent, false sinon
     */
    public boolean contains(Game game) {
        return games.contains(game);
    }
}
