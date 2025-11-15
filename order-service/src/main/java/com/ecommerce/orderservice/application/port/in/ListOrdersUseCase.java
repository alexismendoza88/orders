package com.ecommerce.orderservice.application.port.in;

import com.ecommerce.orderservice.application.dto.OrderResponse;
import reactor.core.publisher.Flux;

public interface ListOrdersUseCase {
    Flux<OrderResponse> listOrdersByCustomer(String customerId, int page, int size);
}

