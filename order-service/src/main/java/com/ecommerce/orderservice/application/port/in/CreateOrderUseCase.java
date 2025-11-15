package com.ecommerce.orderservice.application.port.in;

import com.ecommerce.orderservice.application.dto.CreateOrderRequest;
import com.ecommerce.orderservice.application.dto.OrderResponse;
import reactor.core.publisher.Mono;

public interface CreateOrderUseCase {
    Mono<OrderResponse> createOrder(CreateOrderRequest request);
}

