package com.ecommerce.orderservice.infrastructure.eventstore.repository;

import com.ecommerce.orderservice.infrastructure.eventstore.entity.EventEntity;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Repository
public interface EventMongoRepository extends ReactiveMongoRepository<EventEntity, String> {
    Flux<EventEntity> findByAggregateIdOrderByOccurredAt(UUID aggregateId);
}

