package com.ecommerce.orderservice.application.service;

import com.ecommerce.orderservice.application.dto.CreateOrderRequest;
import com.ecommerce.orderservice.application.dto.OrderResponse;
import com.ecommerce.orderservice.application.mapper.OrderMapper;
import com.ecommerce.orderservice.application.port.in.*;
import com.ecommerce.orderservice.application.port.out.EventPublisher;
import com.ecommerce.orderservice.application.port.out.EventStore;
import com.ecommerce.orderservice.domain.event.OrderCreatedEvent;
import com.ecommerce.orderservice.domain.event.OrderCancelledEvent;
import com.ecommerce.orderservice.domain.model.Order;
import com.ecommerce.orderservice.domain.model.OrderItem;
import com.ecommerce.orderservice.domain.model.OrderStatus;
import com.ecommerce.orderservice.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService implements CreateOrderUseCase, GetOrderUseCase, ListOrdersUseCase, CancelOrderUseCase {

    private final OrderRepository orderRepository;
    private final EventPublisher eventPublisher;
    private final EventStore eventStore;
    private final OrderMapper orderMapper;

    @Override
    public Mono<OrderResponse> createOrder(CreateOrderRequest request) {
        log.info("Creating order for customer: {}", request.getCustomerId());

        Order order = new Order();
        order.setCustomerId(request.getCustomerId());
        order.setShippingAddress(request.getShippingAddress());

        request.getItems().forEach(itemRequest ->
                order.addItem(OrderItem.of(
                        itemRequest.getProductId(),
                        itemRequest.getProductName(),
                        itemRequest.getQuantity(),
                        itemRequest.getUnitPrice()
                ))
        );

        return orderRepository.save(order)
                .flatMap(savedOrder -> {
                    OrderCreatedEvent event = OrderCreatedEvent.from(savedOrder);
                    return eventStore.save(event)
                            .then(eventPublisher.publish(event))
                            .thenReturn(savedOrder);
                })
                .map(orderMapper::toResponse)
                .doOnSuccess(response -> log.info("Order created successfully: {}", response.getId()))
                .doOnError(error -> log.error("Error creating order", error));
    }

    @Override
    public Mono<OrderResponse> getOrderById(UUID orderId) {
        log.debug("Fetching order: {}", orderId);
        return orderRepository.findById(orderId)
                .map(orderMapper::toResponse)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Order not found: " + orderId)));
    }

    @Override
    public Flux<OrderResponse> listOrdersByCustomer(String customerId, int page, int size) {
        log.debug("Listing orders for customer: {}, page: {}, size: {}", customerId, page, size);
        return orderRepository.findByCustomerId(customerId, page, size)
                .map(orderMapper::toResponse);
    }

    @Override
    public Mono<Void> cancelOrder(UUID orderId, String reason) {
        log.info("Cancelling order: {}, reason: {}", orderId, reason);
        return orderRepository.findById(orderId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Order not found: " + orderId)))
                .flatMap(order -> {
                    order.cancel();
                    return orderRepository.save(order)
                            .flatMap(savedOrder -> {
                                OrderCancelledEvent event = OrderCancelledEvent.from(savedOrder, reason);
                                return eventStore.save(event)
                                        .then(eventPublisher.publish(event));
                            });
                })
                .then()
                .doOnSuccess(v -> log.info("Order cancelled successfully: {}", orderId))
                .doOnError(error -> log.error("Error cancelling order: {}", orderId, error));
    }
}

