package com.ecommerce.orderservice.infrastructure.eventstore.entity;

import com.ecommerce.orderservice.domain.event.DomainEvent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "events")
public class EventEntity {
    @Id
    private String id;
    private UUID eventId;
    private UUID aggregateId;
    private String eventType;
    private LocalDateTime occurredAt;
    private Map<String, Object> eventData;

    public static EventEntity from(DomainEvent event) {
        return EventEntity.builder()
                .id(UUID.randomUUID().toString())
                .eventId(event.getEventId())
                .aggregateId(event.getAggregateId())
                .eventType(event.getEventType())
                .occurredAt(event.getOccurredAt())
                .eventData(Map.of(
                        "eventId", event.getEventId().toString(),
                        "aggregateId", event.getAggregateId().toString(),
                        "eventType", event.getEventType(),
                        "occurredAt", event.getOccurredAt().toString()
                ))
                .build();
    }

    public DomainEvent toDomainEvent() {
        // This is a simplified version. In a real implementation,
        // you would deserialize the eventData back to the specific event type
        return new DomainEvent() {
            @Override
            public UUID getEventId() {
                return eventId;
            }

            @Override
            public UUID getAggregateId() {
                return aggregateId;
            }

            @Override
            public LocalDateTime getOccurredAt() {
                return occurredAt;
            }

            @Override
            public String getEventType() {
                return eventType;
            }
        };
    }
}

