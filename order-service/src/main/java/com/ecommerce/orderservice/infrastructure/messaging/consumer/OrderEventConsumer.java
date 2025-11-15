package com.ecommerce.orderservice.infrastructure.messaging.consumer;

import com.ecommerce.orderservice.domain.model.Order;
import com.ecommerce.orderservice.domain.model.OrderStatus;
import com.ecommerce.orderservice.domain.repository.OrderRepository;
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

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final OrderRepository orderRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "payment-processed", groupId = "order-service-group")
    public void handlePaymentProcessed(@Payload String message,
                                       @Header(KafkaHeaders.RECEIVED_KEY) String key,
                                       Acknowledgment acknowledgment) {
        log.info("Received payment-processed event for order: {}", key);
        
        Mono.fromCallable(() -> {
            JsonNode jsonNode = objectMapper.readTree(message);
            UUID orderId = UUID.fromString(key);
            String status = jsonNode.get("status").asText();
            
            return orderRepository.findById(orderId)
                    .flatMap(order -> {
                        if ("SUCCESS".equals(status)) {
                            order.transitionTo(OrderStatus.PAID);
                        } else {
                            order.transitionTo(OrderStatus.FAILED);
                        }
                        return orderRepository.save(order);
                    })
                    .subscribeOn(Schedulers.boundedElastic())
                    .block();
        })
        .subscribeOn(Schedulers.boundedElastic())
        .subscribe(
                result -> {
                    log.info("Order status updated successfully: {}", key);
                    acknowledgment.acknowledge();
                },
                error -> {
                    log.error("Error processing payment-processed event: {}", key, error);
                    // In a real scenario, implement retry logic or dead letter queue
                }
        );
    }

    @KafkaListener(topics = "inventory-validated", groupId = "order-service-group")
    public void handleInventoryValidated(@Payload String message,
                                         @Header(KafkaHeaders.RECEIVED_KEY) String key,
                                         Acknowledgment acknowledgment) {
        log.info("Received inventory-validated event for order: {}", key);
        
        Mono.fromCallable(() -> {
            JsonNode jsonNode = objectMapper.readTree(message);
            UUID orderId = UUID.fromString(key);
            boolean validated = jsonNode.get("validated").asBoolean();
            
            return orderRepository.findById(orderId)
                    .flatMap(order -> {
                        if (validated) {
                            order.transitionTo(OrderStatus.CONFIRMED);
                        } else {
                            order.transitionTo(OrderStatus.FAILED);
                        }
                        return orderRepository.save(order);
                    })
                    .subscribeOn(Schedulers.boundedElastic())
                    .block();
        })
        .subscribeOn(Schedulers.boundedElastic())
        .subscribe(
                result -> {
                    log.info("Order status updated after inventory validation: {}", key);
                    acknowledgment.acknowledge();
                },
                error -> {
                    log.error("Error processing inventory-validated event: {}", key, error);
                }
        );
    }
}

