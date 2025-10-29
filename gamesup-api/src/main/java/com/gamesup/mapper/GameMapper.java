package com.gamesup.mapper;

import com.gamesup.dto.request.GameRequest;
import com.gamesup.dto.response.GameResponse;
import com.gamesup.entity.Author;
import com.gamesup.entity.Game;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper pour l'entité Game.
 */
@Mapper(componentModel = "spring")
public interface GameMapper {

    /**
     * Convertit une entité Game en GameResponse.
     */
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "publisherName", source = "publisher.name")
    @Mapping(target = "publisherId", source = "publisher.id")
    @Mapping(target = "authorNames", source = "authors", qualifiedByName = "authorsToNames")
    @Mapping(target = "averageRating", expression = "java(game.getAverageRating())")
    @Mapping(target = "reviewCount", expression = "java(game.getReviews() != null ? game.getReviews().size() : 0)")
    @Mapping(target = "stockAvailable", expression = "java(game.getInventory() != null ? game.getInventory().getQuantityAvailable() - game.getInventory().getQuantityReserved() : 0)")
    GameResponse toResponse(Game game);

    /**
     * Convertit une liste d'entités Game en liste de GameResponse.
     */
    List<GameResponse> toResponseList(List<Game> games);

    /**
     * Méthode helper pour extraire les noms des auteurs.
     */
    @Named("authorsToNames")
    default List<String> authorsToNames(List<Author> authors) {
        if (authors == null) return List.of();
        return authors.stream()
                .map(Author::getName)
                .collect(Collectors.toList());
    }

    /**
     * Convertit un GameRequest en Game (mapping partiel pour la création).
     * Les relations (category, publisher, authors) seront définies dans le service.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "publisher", ignore = true)
    @Mapping(target = "authors", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    @Mapping(target = "inventory", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Game toEntity(GameRequest request);
}
