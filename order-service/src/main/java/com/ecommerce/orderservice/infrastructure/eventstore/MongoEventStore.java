package com.ecommerce.orderservice.infrastructure.eventstore;

import com.ecommerce.orderservice.application.port.out.EventStore;
import com.ecommerce.orderservice.domain.event.DomainEvent;
import com.ecommerce.orderservice.infrastructure.eventstore.entity.EventEntity;
import com.ecommerce.orderservice.infrastructure.eventstore.repository.EventMongoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class MongoEventStore implements EventStore {

    private final EventMongoRepository eventMongoRepository;

    @Override
    public Mono<Void> save(DomainEvent event) {
        log.debug("Saving event to event store: {}", event.getEventId());
        EventEntity entity = EventEntity.from(event);
        return eventMongoRepository.save(entity)
                .doOnSuccess(e -> log.debug("Event saved successfully: {}", e.getEventId()))
                .then();
    }

    @Override
    public Flux<DomainEvent> getEventsByAggregateId(UUID aggregateId) {
        log.debug("Fetching events for aggregate: {}", aggregateId);
        return eventMongoRepository.findByAggregateIdOrderByOccurredAt(aggregateId)
                .map(EventEntity::toDomainEvent);
    }
}

