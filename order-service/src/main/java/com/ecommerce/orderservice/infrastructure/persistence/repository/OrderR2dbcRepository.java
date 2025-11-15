package com.ecommerce.orderservice.infrastructure.persistence.repository;

import com.ecommerce.orderservice.infrastructure.persistence.entity.OrderEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Repository
public interface OrderR2dbcRepository extends ReactiveCrudRepository<OrderEntity, UUID> {
    
    @Query("SELECT * FROM orders WHERE customer_id = :customerId ORDER BY created_at DESC LIMIT :size OFFSET :offset")
    Flux<OrderEntity> findByCustomerId(String customerId, int size, int offset);
}

