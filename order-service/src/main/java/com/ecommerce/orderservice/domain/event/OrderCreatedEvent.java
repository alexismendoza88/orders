package com.ecommerce.orderservice.domain.event;

import com.ecommerce.orderservice.domain.model.Order;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
@Builder
public class OrderCreatedEvent implements DomainEvent {
    private UUID eventId;
    private UUID aggregateId;
    private LocalDateTime occurredAt;
    private String customerId;
    private List<Map<String, Object>> items;
    private BigDecimal totalAmount;
    private String shippingAddress;

    public static OrderCreatedEvent from(Order order) {
        List<Map<String, Object>> itemsData = order.getItems().stream()
                .map(item -> {
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("productId", item.getProductId());
                    itemMap.put("productName", item.getProductName());
                    itemMap.put("quantity", item.getQuantity());
                    itemMap.put("unitPrice", item.getUnitPrice());
                    return itemMap;
                })
                .collect(Collectors.toList());

        return OrderCreatedEvent.builder()
                .eventId(UUID.randomUUID())
                .aggregateId(order.getId())
                .occurredAt(LocalDateTime.now())
                .customerId(order.getCustomerId())
                .items(itemsData)
                .totalAmount(order.getTotalAmount())
                .shippingAddress(order.getShippingAddress())
                .build();
    }

    @Override
    public String getEventType() {
        return "OrderCreated";
    }
}

