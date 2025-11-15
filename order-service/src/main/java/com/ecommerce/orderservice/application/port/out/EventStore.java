package com.ecommerce.orderservice.application.port.out;

import com.ecommerce.orderservice.domain.event.DomainEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface EventStore {
    Mono<Void> save(DomainEvent event);
    Flux<DomainEvent> getEventsByAggregateId(UUID aggregateId);
}

