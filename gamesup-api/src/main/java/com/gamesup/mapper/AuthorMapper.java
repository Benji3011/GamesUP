package com.gamesup.mapper;

import com.gamesup.dto.request.AuthorRequest;
import com.gamesup.dto.response.AuthorResponse;
import com.gamesup.entity.Author;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AuthorMapper {

    @Mapping(target = "gameCount", expression = "java(author.getGames() != null ? author.getGames().size() : 0)")
    AuthorResponse toResponse(Author author);

    List<AuthorResponse> toResponseList(List<Author> authors);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "games", ignore = true)
    Author toEntity(AuthorRequest request);
}
