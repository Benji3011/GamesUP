package com.gamesup.mapper;

import com.gamesup.dto.request.ReviewRequest;
import com.gamesup.dto.response.ReviewResponse;
import com.gamesup.entity.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    @Mapping(target = "userName", expression = "java(review.getUser().getFirstName() + ' ' + review.getUser().getLastName())")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "gameName", source = "game.name")
    @Mapping(target = "gameId", source = "game.id")
    ReviewResponse toResponse(Review review);

    List<ReviewResponse> toResponseList(List<Review> reviews);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "game", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Review toEntity(ReviewRequest request);
}
