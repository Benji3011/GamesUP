package com.gamesup.mapper;

import com.gamesup.dto.request.ReviewRequest;
import com.gamesup.dto.response.ReviewResponse;
import com.gamesup.entity.Game;
import com.gamesup.entity.Review;
import com.gamesup.entity.User;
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
public class ReviewMapperImpl implements ReviewMapper {

    @Override
    public ReviewResponse toResponse(Review review) {
        if ( review == null ) {
            return null;
        }

        ReviewResponse.ReviewResponseBuilder reviewResponse = ReviewResponse.builder();

        reviewResponse.userId( reviewUserId( review ) );
        reviewResponse.gameName( reviewGameName( review ) );
        reviewResponse.gameId( reviewGameId( review ) );
        reviewResponse.id( review.getId() );
        reviewResponse.rating( review.getRating() );
        reviewResponse.comment( review.getComment() );
        reviewResponse.createdAt( review.getCreatedAt() );
        reviewResponse.updatedAt( review.getUpdatedAt() );

        reviewResponse.userName( review.getUser().getFirstName() + ' ' + review.getUser().getLastName() );

        return reviewResponse.build();
    }

    @Override
    public List<ReviewResponse> toResponseList(List<Review> reviews) {
        if ( reviews == null ) {
            return null;
        }

        List<ReviewResponse> list = new ArrayList<ReviewResponse>( reviews.size() );
        for ( Review review : reviews ) {
            list.add( toResponse( review ) );
        }

        return list;
    }

    @Override
    public Review toEntity(ReviewRequest request) {
        if ( request == null ) {
            return null;
        }

        Review.ReviewBuilder review = Review.builder();

        review.rating( request.getRating() );
        review.comment( request.getComment() );

        return review.build();
    }

    private Long reviewUserId(Review review) {
        if ( review == null ) {
            return null;
        }
        User user = review.getUser();
        if ( user == null ) {
            return null;
        }
        Long id = user.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String reviewGameName(Review review) {
        if ( review == null ) {
            return null;
        }
        Game game = review.getGame();
        if ( game == null ) {
            return null;
        }
        String name = game.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }

    private Long reviewGameId(Review review) {
        if ( review == null ) {
            return null;
        }
        Game game = review.getGame();
        if ( game == null ) {
            return null;
        }
        Long id = game.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
