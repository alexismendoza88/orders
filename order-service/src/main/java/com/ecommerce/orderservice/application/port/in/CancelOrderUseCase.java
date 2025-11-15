package com.ecommerce.orderservice.application.port.in;

import reactor.core.publisher.Mono;

import java.util.UUID;

public interface CancelOrderUseCase {
    Mono<Void> cancelOrder(UUID orderId, String reason);
}

