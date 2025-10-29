package com.gamesup.mapper;

import com.gamesup.dto.response.PurchaseResponse;
import com.gamesup.entity.Purchase;
import com.gamesup.entity.PurchaseLine;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface PurchaseMapper {

    @Mapping(target = "items", source = "purchaseLines", qualifiedByName = "linesToLineResponses")
    PurchaseResponse toResponse(Purchase purchase);

    List<PurchaseResponse> toResponseList(List<Purchase> purchases);

    @Named("linesToLineResponses")
    default List<PurchaseResponse.PurchaseLineResponse> linesToLineResponses(List<PurchaseLine> lines) {
        if (lines == null) return List.of();
        return lines.stream()
                .map(line -> PurchaseResponse.PurchaseLineResponse.builder()
                        .id(line.getId())
                        .gameName(line.getGame() != null ? line.getGame().getName() : null)
                        .gameId(line.getGame() != null ? line.getGame().getId() : null)
                        .quantity(line.getQuantity())
                        .unitPrice(line.getUnitPrice())
                        .totalPrice(line.getTotalPrice())
                        .build())
                .collect(Collectors.toList());
    }
}
