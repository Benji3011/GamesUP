package com.gamesup.dto.response;

import com.gamesup.entity.PurchaseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseResponse {

    private Long id;
    private String orderNumber;
    private LocalDateTime purchaseDate;
    private BigDecimal totalAmount;
    private PurchaseStatus status;
    private String shippingAddress;
    private String billingAddress;
    private List<PurchaseLineResponse> items;
    private LocalDateTime createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PurchaseLineResponse {
        private Long id;
        private String gameName;
        private Long gameId;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
    }
}
