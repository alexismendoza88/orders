package com.ecommerce.orderservice.application.port.in;

import com.ecommerce.orderservice.application.dto.OrderResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface GetOrderUseCase {
    Mono<OrderResponse> getOrderById(UUID orderId);
}

