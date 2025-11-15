package com.ecommerce.orderservice.domain.repository;

import com.ecommerce.orderservice.domain.model.Order;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface OrderRepository {
    Mono<Order> save(Order order);
    Mono<Order> findById(UUID id);
    Flux<Order> findByCustomerId(String customerId, int page, int size);
    Mono<Boolean> existsById(UUID id);
}

