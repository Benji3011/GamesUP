package com.gamesup.mapper;

import com.gamesup.dto.request.PublisherRequest;
import com.gamesup.dto.response.PublisherResponse;
import com.gamesup.entity.Publisher;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PublisherMapper {

    @Mapping(target = "gameCount", expression = "java(publisher.getGames() != null ? publisher.getGames().size() : 0)")
    PublisherResponse toResponse(Publisher publisher);

    List<PublisherResponse> toResponseList(List<Publisher> publishers);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "games", ignore = true)
    Publisher toEntity(PublisherRequest request);
}
