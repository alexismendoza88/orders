package com.ecommerce.orderservice.domain.model;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class OrderItem {
    String productId;
    String productName;
    Integer quantity;
    BigDecimal unitPrice;
    BigDecimal totalPrice;

    public static OrderItem of(String productId, String productName, Integer quantity, BigDecimal unitPrice) {
        BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity));
        return OrderItem.builder()
                .productId(productId)
                .productName(productName)
                .quantity(quantity)
                .unitPrice(unitPrice)
                .totalPrice(totalPrice)
                .build();
    }
}

