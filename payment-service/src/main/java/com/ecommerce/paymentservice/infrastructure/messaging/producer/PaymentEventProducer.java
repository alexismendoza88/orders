package com.ecommerce.paymentservice.infrastructure.messaging.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishPaymentProcessed(UUID orderId, boolean success) {
        Map<String, Object> event = new HashMap<>();
        event.put("orderId", orderId.toString());
        event.put("status", success ? "SUCCESS" : "FAILED");
        event.put("timestamp", System.currentTimeMillis());
        
        log.info("Publishing payment-processed event for order: {}, status: {}", orderId, event.get("status"));
        kafkaTemplate.send("payment-processed", orderId.toString(), event);
    }
}

