package com.gamesup.dto.ml;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO de réponse de l'API ML Python.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationResponseML {
    private Integer userId;
    private List<Integer> recommendedGameIds;
    private List<Double> confidenceScores;
    private Integer neighborsUsed;
    private String timestamp;
}
