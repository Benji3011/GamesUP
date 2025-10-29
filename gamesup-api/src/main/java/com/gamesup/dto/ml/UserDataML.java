package com.gamesup.dto.ml;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * DTO représentant les données utilisateur pour l'API ML Python.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDataML {
    private Integer userId;
    private List<Integer> purchaseHistory;
    private Map<Integer, Integer> reviewRatings;
    private List<Integer> wishlistGames;
    private List<Integer> preferredCategories;
    private Double averagePriceRange;
}
