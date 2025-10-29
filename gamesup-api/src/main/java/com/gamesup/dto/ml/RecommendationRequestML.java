package com.gamesup.dto.ml;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO de requête pour l'API ML Python.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationRequestML {
    private UserDataML userData;
    private Integer kNeighbors;
    private Integer nRecommendations;
}
