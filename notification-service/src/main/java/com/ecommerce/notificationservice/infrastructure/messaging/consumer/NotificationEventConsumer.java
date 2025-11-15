package com.ecommerce.notificationservice.infrastructure.messaging.consumer;

import com.ecommerce.notificationservice.application.dto.CreateNotificationCommand;
import com.ecommerce.notificationservice.application.port.in.CreateNotificationUseCase;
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
public class NotificationEventConsumer {

    private final CreateNotificationUseCase createNotificationUseCase;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "order-created", groupId = "notification-service-group")
    public void handleOrderCreated(@Payload String message,
                                    @Header(KafkaHeaders.RECEIVED_KEY) String key,
                                    Acknowledgment acknowledgment) {
        log.info("Received order-created event for order: {}", key);
        processNotification(message, key, "ORDER_CREATED", "Order Created", 
                "Your order has been created and is being processed.", acknowledgment);
    }

    @KafkaListener(topics = "order-confirmed", groupId = "notification-service-group")
    public void handleOrderConfirmed(@Payload String message,
                                      @Header(KafkaHeaders.RECEIVED_KEY) String key,
                                      Acknowledgment acknowledgment) {
        log.info("Received order-confirmed event for order: {}", key);
        processNotification(message, key, "ORDER_CONFIRMED", "Order Confirmed",
                "Your order has been confirmed and payment is being processed.", acknowledgment);
    }

    @KafkaListener(topics = "payment-processed", groupId = "notification-service-group")
    public void handlePaymentProcessed(@Payload String message,
                                       @Header(KafkaHeaders.RECEIVED_KEY) String key,
                                       Acknowledgment acknowledgment) {
        log.info("Received payment-processed event for order: {}", key);
        
        Mono.fromCallable(() -> {
            JsonNode jsonNode = objectMapper.readTree(message);
            String status = jsonNode.get("status").asText();
            UUID orderId = UUID.fromString(key);
            String customerId = jsonNode.has("customerId") 
                    ? jsonNode.get("customerId").asText() 
                    : "unknown";
            
            String subject = "SUCCESS".equals(status) ? "Payment Successful" : "Payment Failed";
            String messageText = "SUCCESS".equals(status) 
                    ? "Your payment has been processed successfully." 
                    : "Your payment could not be processed. Please try again.";
            
            CreateNotificationCommand command = CreateNotificationCommand.builder()
                    .orderId(orderId)
                    .customerId(customerId)
                    .type("PAYMENT_PROCESSED")
                    .subject(subject)
                    .message(messageText)
                    .channel("EMAIL")
                    .build();
            
            return createNotificationUseCase.createNotification(command)
                    .subscribeOn(Schedulers.boundedElastic())
                    .block();
        })
        .subscribeOn(Schedulers.boundedElastic())
        .subscribe(
                result -> {
                    log.info("Notification saved successfully for order: {}", key);
                    acknowledgment.acknowledge();
                },
                error -> {
                    log.error("Error processing notification for order: {}", key, error);
                }
        );
    }

    private void processNotification(String message, String key, String type, 
                                     String subject, String messageText, Acknowledgment acknowledgment) {
        Mono.fromCallable(() -> {
            JsonNode jsonNode = objectMapper.readTree(message);
            UUID orderId = UUID.fromString(key);
            String customerId = jsonNode.has("customerId") 
                    ? jsonNode.get("customerId").asText() 
                    : "unknown";
            
            CreateNotificationCommand command = CreateNotificationCommand.builder()
                    .orderId(orderId)
                    .customerId(customerId)
                    .type(type)
                    .subject(subject)
                    .message(messageText)
                    .channel("EMAIL")
                    .build();
            
            return createNotificationUseCase.createNotification(command)
                    .subscribeOn(Schedulers.boundedElastic())
                    .block();
        })
        .subscribeOn(Schedulers.boundedElastic())
        .subscribe(
                result -> {
                    log.info("Notification saved successfully for order: {}", key);
                    acknowledgment.acknowledge();
                },
                error -> {
                    log.error("Error processing notification for order: {}", key, error);
                }
        );
    }
}

