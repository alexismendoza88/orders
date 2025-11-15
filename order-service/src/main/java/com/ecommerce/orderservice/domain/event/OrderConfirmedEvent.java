package com.ecommerce.orderservice.domain.event;

import com.ecommerce.orderservice.domain.model.Order;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class OrderConfirmedEvent implements DomainEvent {
    private UUID eventId;
    private UUID aggregateId;
    private LocalDateTime occurredAt;
    private String customerId;

    public static OrderConfirmedEvent from(Order order) {
        return OrderConfirmedEvent.builder()
                .eventId(UUID.randomUUID())
                .aggregateId(order.getId())
                .occurredAt(LocalDateTime.now())
                .customerId(order.getCustomerId())
                .build();
    }

    @Override
    public String getEventType() {
        return "OrderConfirmed";
    }
}

