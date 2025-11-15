package com.ecommerce.paymentservice.infrastructure.persistence.repository;

import com.ecommerce.paymentservice.infrastructure.persistence.entity.PaymentEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface PaymentR2dbcRepository extends ReactiveCrudRepository<PaymentEntity, UUID> {
    Mono<PaymentEntity> findByOrderId(UUID orderId);
}

