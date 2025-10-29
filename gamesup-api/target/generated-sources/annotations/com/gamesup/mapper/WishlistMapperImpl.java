package com.gamesup.mapper;

import com.gamesup.dto.response.WishlistResponse;
import com.gamesup.entity.User;
import com.gamesup.entity.Wishlist;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-26T02:59:26+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.16 (Ubuntu)"
)
@Component
public class WishlistMapperImpl implements WishlistMapper {

    @Autowired
    private GameMapper gameMapper;

    @Override
    public WishlistResponse toResponse(Wishlist wishlist) {
        if ( wishlist == null ) {
            return null;
        }

        WishlistResponse.WishlistResponseBuilder wishlistResponse = WishlistResponse.builder();

        wishlistResponse.userId( wishlistUserId( wishlist ) );
        wishlistResponse.games( gameMapper.toResponseList( wishlist.getGames() ) );
        wishlistResponse.id( wishlist.getId() );
        wishlistResponse.createdAt( wishlist.getCreatedAt() );

        wishlistResponse.count( wishlist.getGames() != null ? wishlist.getGames().size() : 0 );

        return wishlistResponse.build();
    }

    private Long wishlistUserId(Wishlist wishlist) {
        if ( wishlist == null ) {
            return null;
        }
        User user = wishlist.getUser();
        if ( user == null ) {
            return null;
        }
        Long id = user.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
