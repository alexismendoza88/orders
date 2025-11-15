package com.ecommerce.orderservice.infrastructure.messaging;

import com.ecommerce.orderservice.application.port.out.EventPublisher;
import com.ecommerce.orderservice.domain.event.DomainEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaEventPublisher implements EventPublisher {

    private final KafkaTemplate<String, DomainEvent> kafkaTemplate;

    @Override
    public Mono<Void> publish(DomainEvent event) {
        String topic = getTopicForEvent(event);
        log.info("Publishing event {} to topic {}", event.getEventType(), topic);
        
        return Mono.fromFuture(() -> {
            CompletableFuture<SendResult<String, DomainEvent>> future = 
                    kafkaTemplate.send(topic, event.getAggregateId().toString(), event);
            return future;
        })
        .subscribeOn(Schedulers.boundedElastic())
        .doOnSuccess(result -> log.info("Event published successfully: {}", event.getEventId()))
        .doOnError(error -> log.error("Error publishing event: {}", event.getEventId(), error))
        .then();
    }

    private String getTopicForEvent(DomainEvent event) {
        return switch (event.getEventType()) {
            case "OrderCreated" -> "order-created";
            case "OrderConfirmed" -> "order-confirmed";
            case "OrderCancelled" -> "order-cancelled";
            default -> "domain-events";
        };
    }
}

