package com.ecommerce.paymentservice.application.service;

import com.ecommerce.paymentservice.application.dto.PaymentResponse;
import com.ecommerce.paymentservice.application.dto.ProcessPaymentCommand;
import com.ecommerce.paymentservice.application.mapper.PaymentMapper;
import com.ecommerce.paymentservice.application.port.in.GetPaymentUseCase;
import com.ecommerce.paymentservice.application.port.in.ProcessPaymentUseCase;
import com.ecommerce.paymentservice.application.port.in.RetryPaymentUseCase;
import com.ecommerce.paymentservice.application.port.out.PaymentRepository;
import com.ecommerce.paymentservice.infrastructure.messaging.producer.PaymentEventProducer;
import com.ecommerce.paymentservice.domain.model.Payment;
import com.ecommerce.paymentservice.domain.model.PaymentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService implements GetPaymentUseCase, ProcessPaymentUseCase, RetryPaymentUseCase {

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final PaymentEventProducer eventProducer;
    private final Random random = new Random();
    private static final double SUCCESS_RATE = 0.85;

    @Override
    public Mono<PaymentResponse> getPaymentByOrderId(UUID orderId) {
        log.debug("Fetching payment for order: {}", orderId);
        return paymentRepository.findByOrderId(orderId)
                .map(paymentMapper::toResponse)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Payment not found for order: " + orderId)));
    }

    @Override
    public Mono<Void> processPayment(ProcessPaymentCommand command) {
        log.info("Processing payment for order: {}", command.getOrderId());
        
        // Check idempotency
        return paymentRepository.existsByOrderId(command.getOrderId())
                .flatMap(exists -> {
                    if (exists) {
                        log.info("Payment already exists for order: {}", command.getOrderId());
                        return Mono.empty();
                    }
                    
                    Payment payment = Payment.builder()
                            .id(UUID.randomUUID())
                            .orderId(command.getOrderId())
                            .customerId(command.getCustomerId())
                            .amount(command.getAmount())
                            .status(PaymentStatus.PROCESSING)
                            .paymentMethod(command.getPaymentMethod())
                            .createdAt(LocalDateTime.now())
                            .build();
                    
                    return paymentRepository.save(payment)
                            .flatMap(savedPayment -> {
                                // Simulate payment processing delay
                                return Mono.delay(java.time.Duration.ofSeconds(2))
                                        .then(processPaymentLogic(savedPayment));
                            });
                })
                .then();
    }

    private Mono<Payment> processPaymentLogic(Payment payment) {
        boolean success = random.nextDouble() < SUCCESS_RATE;
        
        PaymentStatus finalStatus = success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED;
        String transactionId = success ? UUID.randomUUID().toString() : null;
        String failureReason = success ? null : "Payment gateway declined transaction";
        
        payment.setStatus(finalStatus);
        payment.setTransactionId(transactionId);
        payment.setFailureReason(failureReason);
        payment.setProcessedAt(LocalDateTime.now());
        
        return paymentRepository.save(payment)
                .doOnSuccess(p -> {
                    log.info("Payment processed: orderId={}, status={}", 
                            p.getOrderId(), p.getStatus());
                    // Publish payment event
                    eventProducer.publishPaymentProcessed(p.getOrderId(), 
                            p.getStatus() == PaymentStatus.SUCCESS);
                });
    }

    @Override
    public Mono<Void> retryPayment(UUID orderId) {
        log.info("Retrying payment for order: {}", orderId);
        return paymentRepository.findByOrderId(orderId)
                .switchIfEmpty(Mono.error(new IllegalArgumentException("Payment not found for order: " + orderId)))
                .flatMap(payment -> {
                    if (payment.getStatus() != PaymentStatus.FAILED) {
                        return Mono.error(new IllegalStateException(
                                "Payment cannot be retried. Current status: " + payment.getStatus()));
                    }
                    
                    payment.setStatus(PaymentStatus.PROCESSING);
                    payment.setFailureReason(null);
                    
                    return paymentRepository.save(payment)
                            .flatMap(savedPayment -> {
                                return Mono.delay(java.time.Duration.ofSeconds(2))
                                        .then(processPaymentLogic(savedPayment));
                            });
                })
                .then();
    }
}

