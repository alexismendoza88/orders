package com.ecommerce.orderservice.infrastructure.web;

import com.ecommerce.orderservice.application.dto.CreateOrderRequest;
import com.ecommerce.orderservice.application.dto.OrderResponse;
import com.ecommerce.orderservice.application.port.in.*;
import com.ecommerce.orderservice.domain.event.DomainEvent;
import com.ecommerce.orderservice.application.port.out.EventStore;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;
    private final ListOrdersUseCase listOrdersUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final EventStore eventStore;

    @PostMapping
    public Mono<ResponseEntity<OrderResponse>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        log.info("POST /api/v1/orders - Creating order for customer: {}", request.getCustomerId());
        return createOrderUseCase.createOrder(request)
                .map(ResponseEntity.status(HttpStatus.CREATED)::body)
                .onErrorResume(error -> {
                    log.error("Error creating order", error);
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
                });
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<OrderResponse>> getOrder(@PathVariable UUID id) {
        log.debug("GET /api/v1/orders/{}", id);
        return getOrderUseCase.getOrderById(id)
                .map(ResponseEntity::ok)
                .onErrorResume(IllegalArgumentException.class, error -> {
                    log.warn("Order not found: {}", id);
                    return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
                })
                .onErrorResume(error -> {
                    log.error("Error fetching order: {}", id, error);
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
                });
    }

    @GetMapping
    public Flux<OrderResponse> listOrders(
            @RequestParam String customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.debug("GET /api/v1/orders?customerId={}&page={}&size={}", customerId, page, size);
        return listOrdersUseCase.listOrdersByCustomer(customerId, page, size);
    }

    @PatchMapping("/{id}/cancel")
    public Mono<ResponseEntity<Void>> cancelOrder(
            @PathVariable UUID id,
            @RequestParam(required = false, defaultValue = "Customer request") String reason) {
        log.info("PATCH /api/v1/orders/{}/cancel - Cancelling order", id);
        return cancelOrderUseCase.cancelOrder(id, reason)
                .then(Mono.just(ResponseEntity.noContent().<Void>build()))
                .onErrorResume(IllegalArgumentException.class, error -> {
                    log.warn("Order not found or cannot be cancelled: {}", id);
                    return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).build());
                })
                .onErrorResume(IllegalStateException.class, error -> {
                    log.warn("Order cannot be cancelled: {}", id);
                    return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).build());
                })
                .onErrorResume(error -> {
                    log.error("Error cancelling order: {}", id, error);
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
                });
    }

    @GetMapping("/{id}/events")
    public Flux<DomainEvent> getOrderEvents(@PathVariable UUID id) {
        log.debug("GET /api/v1/orders/{}/events", id);
        return eventStore.getEventsByAggregateId(id);
    }
}

