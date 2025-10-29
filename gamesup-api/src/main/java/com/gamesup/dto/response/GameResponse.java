package com.gamesup.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO pour la réponse contenant les informations d'un jeu.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameResponse {

    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer releaseYear;
    private Integer minPlayers;
    private Integer maxPlayers;
    private Integer minAge;
    private Integer playingTime;
    private String imageUrl;
    private Double averageRating;
    private Integer reviewCount;
    private Integer stockAvailable;
    private LocalDateTime createdAt;

    // Relations simplifiées
    private String categoryName;
    private Long categoryId;
    private String publisherName;
    private Long publisherId;
    private List<String> authorNames;
}
