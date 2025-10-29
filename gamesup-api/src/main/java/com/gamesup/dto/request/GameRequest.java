package com.gamesup.dto.request;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO pour la création ou mise à jour d'un jeu.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameRequest {

    @NotBlank(message = "Le nom du jeu est obligatoire")
    @Size(max = 200, message = "Le nom ne peut pas dépasser 200 caractères")
    private String name;

    @Size(max = 5000, message = "La description ne peut pas dépasser 5000 caractères")
    private String description;

    @NotNull(message = "Le prix est obligatoire")
    @DecimalMin(value = "0.01", message = "Le prix doit être supérieur à 0")
    private BigDecimal price;

    @Min(value = 1900, message = "L'année de sortie doit être >= 1900")
    @Max(value = 2100, message = "L'année de sortie doit être <= 2100")
    private Integer releaseYear;

    @Min(value = 1, message = "Le nombre minimum de joueurs doit être >= 1")
    private Integer minPlayers;

    @Min(value = 1, message = "Le nombre maximum de joueurs doit être >= 1")
    private Integer maxPlayers;

    @Min(value = 0, message = "L'âge minimum doit être >= 0")
    private Integer minAge;

    @Min(value = 1, message = "La durée de jeu doit être >= 1 minute")
    private Integer playingTime;

    @Size(max = 500, message = "L'URL de l'image ne peut pas dépasser 500 caractères")
    private String imageUrl;

    @NotNull(message = "La catégorie est obligatoire")
    private Long categoryId;

    @NotNull(message = "L'éditeur est obligatoire")
    private Long publisherId;

    private List<Long> authorIds; // Liste des IDs des auteurs

    @Min(value = 0, message = "La quantité initiale en stock doit être >= 0")
    private Integer initialStock;
}
