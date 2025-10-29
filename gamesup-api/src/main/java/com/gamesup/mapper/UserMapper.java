package com.gamesup.mapper;

import com.gamesup.dto.auth.RegisterRequest;
import com.gamesup.dto.response.UserResponse;
import com.gamesup.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper pour l'entité User.
 * MapStruct génère automatiquement l'implémentation à la compilation.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    /**
     * Convertit une entité User en UserResponse.
     */
    UserResponse toResponse(User user);

    /**
     * Convertit un RegisterRequest en entité User.
     * Le mot de passe sera hashé dans le service avant la persistance.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "purchases", ignore = true)
    @Mapping(target = "wishlist", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    User toEntity(RegisterRequest request);
}
