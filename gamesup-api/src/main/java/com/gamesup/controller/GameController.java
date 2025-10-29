package com.gamesup.controller;

import com.gamesup.dto.request.GameRequest;
import com.gamesup.dto.response.GameResponse;
import com.gamesup.service.GameService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Contrôleur REST pour la gestion des jeux.
 *
 * Endpoints :
 * - GET /api/games : Liste tous les jeux (public)
 * - GET /api/games/{id} : Détails d'un jeu (public)
 * - GET /api/games/search : Recherche par nom (public)
 * - GET /api/games/category/{categoryId} : Jeux par catégorie (public)
 * - GET /api/games/publisher/{publisherId} : Jeux par éditeur (public)
 * - GET /api/games/top-rated : Jeux les mieux notés (public)
 * - POST /api/games : Création d'un jeu (ADMIN uniquement)
 * - PUT /api/games/{id} : Modification d'un jeu (ADMIN uniquement)
 * - DELETE /api/games/{id} : Suppression d'un jeu (ADMIN uniquement)
 *
 * Principes appliqués :
 * - SRP : Responsabilité unique = gestion des requêtes HTTP pour les jeux
 * - DIP : Dépend de l'abstraction GameService
 */
@RestController
@RequestMapping("/api/games")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    /**
     * Récupère tous les jeux avec pagination.
     *
     * @param pageable Paramètres de pagination (page, size, sort)
     * @return Page de jeux
     */
    @GetMapping
    public ResponseEntity<Page<GameResponse>> getAllGames(Pageable pageable) {
        Page<GameResponse> games = gameService.getAllGames(pageable);
        return ResponseEntity.ok(games);
    }

    /**
     * Récupère un jeu par son ID.
     *
     * @param id ID du jeu
     * @return Détails du jeu
     */
    @GetMapping("/{id}")
    public ResponseEntity<GameResponse> getGameById(@PathVariable Long id) {
        GameResponse game = gameService.getGameById(id);
        return ResponseEntity.ok(game);
    }

    /**
     * Recherche des jeux par nom.
     *
     * @param name Nom (partiel) du jeu à rechercher
     * @param pageable Paramètres de pagination
     * @return Page de jeux correspondants
     */
    @GetMapping("/search")
    public ResponseEntity<Page<GameResponse>> searchGamesByName(
            @RequestParam String name,
            Pageable pageable) {
        Page<GameResponse> games = gameService.searchGamesByName(name, pageable);
        return ResponseEntity.ok(games);
    }

    /**
     * Récupère les jeux d'une catégorie.
     *
     * @param categoryId ID de la catégorie
     * @param pageable Paramètres de pagination
     * @return Page de jeux de la catégorie
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<GameResponse>> getGamesByCategory(
            @PathVariable Long categoryId,
            Pageable pageable) {
        Page<GameResponse> games = gameService.getGamesByCategory(categoryId, pageable);
        return ResponseEntity.ok(games);
    }

    /**
     * Récupère les jeux d'un éditeur.
     *
     * @param publisherId ID de l'éditeur
     * @param pageable Paramètres de pagination
     * @return Page de jeux de l'éditeur
     */
    @GetMapping("/publisher/{publisherId}")
    public ResponseEntity<Page<GameResponse>> getGamesByPublisher(
            @PathVariable Long publisherId,
            Pageable pageable) {
        Page<GameResponse> games = gameService.getGamesByPublisher(publisherId, pageable);
        return ResponseEntity.ok(games);
    }

    /**
     * Récupère les jeux les mieux notés.
     *
     * @param pageable Paramètres de pagination
     * @return Page de jeux triés par note décroissante
     */
    @GetMapping("/top-rated")
    public ResponseEntity<Page<GameResponse>> getTopRatedGames(Pageable pageable) {
        Page<GameResponse> games = gameService.getTopRatedGames(pageable);
        return ResponseEntity.ok(games);
    }

    /**
     * Crée un nouveau jeu dans le catalogue.
     * Réservé aux administrateurs.
     *
     * @param request Données du jeu à créer
     * @return Le jeu créé avec status 201 Created
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GameResponse> createGame(@Valid @RequestBody GameRequest request) {
        GameResponse createdGame = gameService.createGame(request);
        return new ResponseEntity<>(createdGame, HttpStatus.CREATED);
    }

    /**
     * Met à jour un jeu existant.
     * Réservé aux administrateurs.
     *
     * @param id ID du jeu à modifier
     * @param request Nouvelles données du jeu
     * @return Le jeu modifié
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<GameResponse> updateGame(
            @PathVariable Long id,
            @Valid @RequestBody GameRequest request) {
        GameResponse updatedGame = gameService.updateGame(id, request);
        return ResponseEntity.ok(updatedGame);
    }

    /**
     * Supprime un jeu du catalogue.
     * Réservé aux administrateurs.
     *
     * @param id ID du jeu à supprimer
     * @return Status 204 No Content
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteGame(@PathVariable Long id) {
        gameService.deleteGame(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Vérifie la disponibilité d'un jeu en stock.
     *
     * @param id ID du jeu
     * @param quantity Quantité souhaitée
     * @return true si disponible, false sinon
     */
    @GetMapping("/{id}/availability")
    public ResponseEntity<Boolean> checkAvailability(
            @PathVariable Long id,
            @RequestParam int quantity) {
        boolean available = gameService.checkAvailability(id, quantity);
        return ResponseEntity.ok(available);
    }
}
