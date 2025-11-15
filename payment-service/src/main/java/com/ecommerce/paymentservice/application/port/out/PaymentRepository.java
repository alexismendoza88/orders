package com.ecommerce.paymentservice.application.port.out;

import com.ecommerce.paymentservice.domain.model.Payment;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface PaymentRepository {
    Mono<Payment> save(Payment payment);
    Mono<Payment> findByOrderId(UUID orderId);
    Mono<Boolean> existsByOrderId(UUID orderId);
}

