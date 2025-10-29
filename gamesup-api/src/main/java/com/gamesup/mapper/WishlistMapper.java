package com.gamesup.mapper;

import com.gamesup.dto.response.WishlistResponse;
import com.gamesup.entity.Wishlist;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {GameMapper.class})
public interface WishlistMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "games", source = "games")
    @Mapping(target = "count", expression = "java(wishlist.getGames() != null ? wishlist.getGames().size() : 0)")
    WishlistResponse toResponse(Wishlist wishlist);
}
