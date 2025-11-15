package com.ecommerce.orderservice.infrastructure.persistence.repository;

import com.ecommerce.orderservice.infrastructure.persistence.entity.OrderItemEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Repository
public interface OrderItemR2dbcRepository extends ReactiveCrudRepository<OrderItemEntity, UUID> {
    Flux<OrderItemEntity> findByOrderId(UUID orderId);
}

