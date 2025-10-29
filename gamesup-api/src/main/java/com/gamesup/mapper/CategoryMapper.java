package com.gamesup.mapper;

import com.gamesup.dto.request.CategoryRequest;
import com.gamesup.dto.response.CategoryResponse;
import com.gamesup.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "gameCount", expression = "java(category.getGames() != null ? category.getGames().size() : 0)")
    CategoryResponse toResponse(Category category);

    List<CategoryResponse> toResponseList(List<Category> categories);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "games", ignore = true)
    Category toEntity(CategoryRequest request);
}
