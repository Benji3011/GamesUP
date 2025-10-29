package com.gamesup.service;

import com.gamesup.dto.response.GameResponse;

import java.util.List;

/**
 * Interface du service de recommandation de jeux.
 *
 * Ce service communique avec l'API Python pour obtenir des recommandations
 * personnalisées basées sur le Machine Learning (algorithme KNN).
 */
public interface RecommendationService {

    /**
     * Obtient des recommandations personnalisées pour un utilisateur.
     *
     * @param userId ID de l'utilisateur
     * @param numberOfRecommendations Nombre de recommandations à retourner
     * @return Liste de jeux recommandés
     */
    List<GameResponse> getRecommendationsForUser(Long userId, int numberOfRecommendations);

    /**
     * Entraîne le modèle ML avec les données actuelles.
     * Cette méthode doit être appelée périodiquement pour maintenir
     * le modèle à jour avec les nouvelles données.
     *
     * @return Statut de l'entraînement
     */
    String trainMLModel();
}
