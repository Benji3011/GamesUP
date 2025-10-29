package com.gamesup.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseRequest {

    @NotEmpty(message = "La commande doit contenir au moins un article")
    private List<PurchaseLineRequest> items;

    @NotBlank(message = "L'adresse de livraison est obligatoire")
    private String shippingAddress;

    @NotBlank(message = "L'adresse de facturation est obligatoire")
    private String billingAddress;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PurchaseLineRequest {
        @NotNull(message = "L'ID du jeu est obligatoire")
        private Long gameId;

        @NotNull(message = "La quantité est obligatoire")
        @Min(value = 1, message = "La quantité doit être >= 1")
        private Integer quantity;
    }
}
