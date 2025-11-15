package com.ecommerce.paymentservice.application.port.in;

import reactor.core.publisher.Mono;

import java.util.UUID;

public interface RetryPaymentUseCase {
    Mono<Void> retryPayment(UUID orderId);
}

