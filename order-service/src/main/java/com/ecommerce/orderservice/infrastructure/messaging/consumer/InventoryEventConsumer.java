package com.ecommerce.orderservice.infrastructure.messaging.consumer;

import com.ecommerce.orderservice.domain.model.Order;
import com.ecommerce.orderservice.domain.model.OrderStatus;
import com.ecommerce.orderservice.domain.repository.OrderRepository;
import com.ecommerce.orderservice.domain.event.OrderConfirmedEvent;
import com.ecommerce.orderservice.application.port.out.EventPublisher;
import com.ecommerce.orderservice.application.port.out.EventStore;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.UUID;

/**
 * Simulated Inventory Service Consumer
 * In a real scenario, this would be a separate service
 * For this implementation, we simulate inventory validation
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryEventConsumer {

    private final OrderRepository orderRepository;
    private final EventPublisher eventPublisher;
    private final EventStore eventStore;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "order-created", groupId = "inventory-validation-group")
    public void handleOrderCreated(@Payload String message,
                                   @Header(KafkaHeaders.RECEIVED_KEY) String key,
                                   Acknowledgment acknowledgment) {
        log.info("Received order-created event for order: {}", key);
        
        Mono.fromCallable(() -> {
            UUID orderId = UUID.fromString(key);
            
            // Simulate inventory validation (always succeeds for demo)
            // In real scenario, this would check inventory availability
            boolean inventoryValid = true;
            
            return orderRepository.findById(orderId)
                    .flatMap(order -> {
                        if (inventoryValid) {
                            order.transitionTo(OrderStatus.CONFIRMED);
                            return orderRepository.save(order)
                                    .flatMap(savedOrder -> {
                                        OrderConfirmedEvent event = OrderConfirmedEvent.from(savedOrder);
                                        return eventStore.save(event)
                                                .then(eventPublisher.publish(event))
                                                .thenReturn(savedOrder);
                                    });
                        } else {
                            order.transitionTo(OrderStatus.FAILED);
                            return orderRepository.save(order);
                        }
                    })
                    .subscribeOn(Schedulers.boundedElastic())
                    .block();
        })
        .subscribeOn(Schedulers.boundedElastic())
        .subscribe(
                result -> {
                    log.info("Inventory validated and order confirmed: {}", key);
                    acknowledgment.acknowledge();
                },
                error -> {
                    log.error("Error processing inventory validation for order: {}", key, error);
                }
        );
    }
}

