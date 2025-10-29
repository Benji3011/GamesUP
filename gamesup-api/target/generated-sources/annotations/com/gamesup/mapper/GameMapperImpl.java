package com.gamesup.mapper;

import com.gamesup.dto.request.GameRequest;
import com.gamesup.dto.response.GameResponse;
import com.gamesup.entity.Category;
import com.gamesup.entity.Game;
import com.gamesup.entity.Publisher;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-26T02:59:26+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.16 (Ubuntu)"
)
@Component
public class GameMapperImpl implements GameMapper {

    @Override
    public GameResponse toResponse(Game game) {
        if ( game == null ) {
            return null;
        }

        GameResponse.GameResponseBuilder gameResponse = GameResponse.builder();

        gameResponse.categoryName( gameCategoryName( game ) );
        gameResponse.categoryId( gameCategoryId( game ) );
        gameResponse.publisherName( gamePublisherName( game ) );
        gameResponse.publisherId( gamePublisherId( game ) );
        gameResponse.authorNames( authorsToNames( game.getAuthors() ) );
        gameResponse.id( game.getId() );
        gameResponse.name( game.getName() );
        gameResponse.description( game.getDescription() );
        gameResponse.price( game.getPrice() );
        gameResponse.releaseYear( game.getReleaseYear() );
        gameResponse.minPlayers( game.getMinPlayers() );
        gameResponse.maxPlayers( game.getMaxPlayers() );
        gameResponse.minAge( game.getMinAge() );
        gameResponse.playingTime( game.getPlayingTime() );
        gameResponse.imageUrl( game.getImageUrl() );
        gameResponse.createdAt( game.getCreatedAt() );

        gameResponse.averageRating( game.getAverageRating() );
        gameResponse.reviewCount( game.getReviews() != null ? game.getReviews().size() : 0 );
        gameResponse.stockAvailable( game.getInventory() != null ? game.getInventory().getQuantityAvailable() - game.getInventory().getQuantityReserved() : 0 );

        return gameResponse.build();
    }

    @Override
    public List<GameResponse> toResponseList(List<Game> games) {
        if ( games == null ) {
            return null;
        }

        List<GameResponse> list = new ArrayList<GameResponse>( games.size() );
        for ( Game game : games ) {
            list.add( toResponse( game ) );
        }

        return list;
    }

    @Override
    public Game toEntity(GameRequest request) {
        if ( request == null ) {
            return null;
        }

        Game.GameBuilder game = Game.builder();

        game.name( request.getName() );
        game.description( request.getDescription() );
        game.price( request.getPrice() );
        game.releaseYear( request.getReleaseYear() );
        game.minPlayers( request.getMinPlayers() );
        game.maxPlayers( request.getMaxPlayers() );
        game.minAge( request.getMinAge() );
        game.playingTime( request.getPlayingTime() );
        game.imageUrl( request.getImageUrl() );

        return game.build();
    }

    private String gameCategoryName(Game game) {
        if ( game == null ) {
            return null;
        }
        Category category = game.getCategory();
        if ( category == null ) {
            return null;
        }
        String name = category.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }

    private Long gameCategoryId(Game game) {
        if ( game == null ) {
            return null;
        }
        Category category = game.getCategory();
        if ( category == null ) {
            return null;
        }
        Long id = category.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String gamePublisherName(Game game) {
        if ( game == null ) {
            return null;
        }
        Publisher publisher = game.getPublisher();
        if ( publisher == null ) {
            return null;
        }
        String name = publisher.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }

    private Long gamePublisherId(Game game) {
        if ( game == null ) {
            return null;
        }
        Publisher publisher = game.getPublisher();
        if ( publisher == null ) {
            return null;
        }
        Long id = publisher.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
