package com.gamesup.mapper;

import com.gamesup.dto.response.PurchaseResponse;
import com.gamesup.entity.Purchase;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-10-26T02:59:26+0100",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.16 (Ubuntu)"
)
@Component
public class PurchaseMapperImpl implements PurchaseMapper {

    @Override
    public PurchaseResponse toResponse(Purchase purchase) {
        if ( purchase == null ) {
            return null;
        }

        PurchaseResponse.PurchaseResponseBuilder purchaseResponse = PurchaseResponse.builder();

        purchaseResponse.items( linesToLineResponses( purchase.getPurchaseLines() ) );
        purchaseResponse.id( purchase.getId() );
        purchaseResponse.orderNumber( purchase.getOrderNumber() );
        purchaseResponse.purchaseDate( purchase.getPurchaseDate() );
        purchaseResponse.totalAmount( purchase.getTotalAmount() );
        purchaseResponse.status( purchase.getStatus() );
        purchaseResponse.shippingAddress( purchase.getShippingAddress() );
        purchaseResponse.billingAddress( purchase.getBillingAddress() );
        purchaseResponse.createdAt( purchase.getCreatedAt() );

        return purchaseResponse.build();
    }

    @Override
    public List<PurchaseResponse> toResponseList(List<Purchase> purchases) {
        if ( purchases == null ) {
            return null;
        }

        List<PurchaseResponse> list = new ArrayList<PurchaseResponse>( purchases.size() );
        for ( Purchase purchase : purchases ) {
            list.add( toResponse( purchase ) );
        }

        return list;
    }
}
