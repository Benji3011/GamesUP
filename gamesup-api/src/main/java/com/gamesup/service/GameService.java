package com.gamesup.service;

import com.gamesup.dto.request.GameRequest;
import com.gamesup.dto.response.GameResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Interface du service de gestion des jeux.
 *
 * Définit les opérations métier pour la gestion du catalogue de jeux.
 */
public interface GameService {

    /**
     * Crée un nouveau jeu dans le catalogue.
     *
     * @param request Données du jeu à créer
     * @return Le jeu créé
     */
    GameResponse createGame(GameRequest request);

    /**
     * Met à jour un jeu existant.
     *
     * @param id ID du jeu à modifier
     * @param request Nouvelles données du jeu
     * @return Le jeu modifié
     */
    GameResponse updateGame(Long id, GameRequest request);

    /**
     * Supprime un jeu du catalogue.
     *
     * @param id ID du jeu à supprimer
     */
    void deleteGame(Long id);

    /**
     * Récupère un jeu par son ID.
     *
     * @param id ID du jeu
     * @return Le jeu correspondant
     */
    GameResponse getGameById(Long id);

    /**
     * Récupère tous les jeux avec pagination.
     *
     * @param pageable Paramètres de pagination
     * @return Page de jeux
     */
    Page<GameResponse> getAllGames(Pageable pageable);

    /**
     * Recherche des jeux par nom.
     *
     * @param name Nom (partiel) du jeu
     * @param pageable Paramètres de pagination
     * @return Page de jeux correspondants
     */
    Page<GameResponse> searchGamesByName(String name, Pageable pageable);

    /**
     * Récupère les jeux d'une catégorie.
     *
     * @param categoryId ID de la catégorie
     * @param pageable Paramètres de pagination
     * @return Page de jeux de la catégorie
     */
    Page<GameResponse> getGamesByCategory(Long categoryId, Pageable pageable);

    /**
     * Récupère les jeux d'un éditeur.
     *
     * @param publisherId ID de l'éditeur
     * @param pageable Paramètres de pagination
     * @return Page de jeux de l'éditeur
     */
    Page<GameResponse> getGamesByPublisher(Long publisherId, Pageable pageable);

    /**
     * Récupère les jeux les mieux notés.
     *
     * @param pageable Paramètres de pagination
     * @return Page de jeux triés par note décroissante
     */
    Page<GameResponse> getTopRatedGames(Pageable pageable);

    /**
     * Vérifie la disponibilité d'un jeu en stock.
     *
     * @param gameId ID du jeu
     * @param quantity Quantité souhaitée
     * @return true si disponible, false sinon
     */
    boolean checkAvailability(Long gameId, int quantity);
}
