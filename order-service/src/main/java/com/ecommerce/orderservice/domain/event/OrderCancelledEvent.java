package com.ecommerce.orderservice.domain.event;

import com.ecommerce.orderservice.domain.model.Order;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class OrderCancelledEvent implements DomainEvent {
    private UUID eventId;
    private UUID aggregateId;
    private LocalDateTime occurredAt;
    private String customerId;
    private String reason;

    public static OrderCancelledEvent from(Order order, String reason) {
        return OrderCancelledEvent.builder()
                .eventId(UUID.randomUUID())
                .aggregateId(order.getId())
                .occurredAt(LocalDateTime.now())
                .customerId(order.getCustomerId())
                .reason(reason)
                .build();
    }

    @Override
    public String getEventType() {
        return "OrderCancelled";
    }
}

