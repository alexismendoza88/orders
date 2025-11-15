package com.ecommerce.paymentservice.infrastructure.messaging.consumer;

import com.ecommerce.paymentservice.application.dto.ProcessPaymentCommand;
import com.ecommerce.paymentservice.application.port.in.ProcessPaymentUseCase;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventConsumer {

    private final ProcessPaymentUseCase processPaymentUseCase;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "order-confirmed", groupId = "payment-service-group")
    public void handleOrderConfirmed(@Payload String message,
                                      @Header(KafkaHeaders.RECEIVED_KEY) String key,
                                      Acknowledgment acknowledgment) {
        log.info("Received order-confirmed event for order: {}", key);
        
        Mono.fromCallable(() -> {
            JsonNode jsonNode = objectMapper.readTree(message);
            UUID orderId = UUID.fromString(key);
            String customerId = jsonNode.get("customerId").asText();
            BigDecimal amount = new BigDecimal(jsonNode.get("totalAmount").asText());
            
            ProcessPaymentCommand command = ProcessPaymentCommand.builder()
                    .orderId(orderId)
                    .customerId(customerId)
                    .amount(amount)
                    .paymentMethod("CREDIT_CARD")
                    .build();
            
            return processPaymentUseCase.processPayment(command)
                    .subscribeOn(Schedulers.boundedElastic())
                    .block();
        })
        .subscribeOn(Schedulers.boundedElastic())
        .subscribe(
                result -> {
                    log.info("Payment processed successfully for order: {}", key);
                    acknowledgment.acknowledge();
                },
                error -> {
                    log.error("Error processing payment for order: {}", key, error);
                }
        );
    }
}

