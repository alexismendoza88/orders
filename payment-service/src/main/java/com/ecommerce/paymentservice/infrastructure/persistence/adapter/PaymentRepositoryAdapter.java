package com.ecommerce.paymentservice.infrastructure.persistence.adapter;

import com.ecommerce.paymentservice.application.port.out.PaymentRepository;
import com.ecommerce.paymentservice.domain.model.Payment;
import com.ecommerce.paymentservice.domain.model.PaymentStatus;
import com.ecommerce.paymentservice.infrastructure.persistence.entity.PaymentEntity;
import com.ecommerce.paymentservice.infrastructure.persistence.repository.PaymentR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PaymentRepositoryAdapter implements PaymentRepository {

    private final PaymentR2dbcRepository paymentR2dbcRepository;

    @Override
    public Mono<Payment> save(Payment payment) {
        PaymentEntity entity = toEntity(payment);
        return paymentR2dbcRepository.save(entity)
                .map(this::toDomain);
    }

    @Override
    public Mono<Payment> findByOrderId(UUID orderId) {
        return paymentR2dbcRepository.findByOrderId(orderId)
                .map(this::toDomain);
    }

    @Override
    public Mono<Boolean> existsByOrderId(UUID orderId) {
        return paymentR2dbcRepository.findByOrderId(orderId)
                .hasElement();
    }

    private Payment toDomain(PaymentEntity entity) {
        return Payment.builder()
                .id(entity.getId())
                .orderId(entity.getOrderId())
                .customerId(entity.getCustomerId())
                .amount(entity.getAmount())
                .status(PaymentStatus.valueOf(entity.getStatus()))
                .paymentMethod(entity.getPaymentMethod())
                .transactionId(entity.getTransactionId())
                .failureReason(entity.getFailureReason())
                .createdAt(entity.getCreatedAt())
                .processedAt(entity.getProcessedAt())
                .build();
    }

    private PaymentEntity toEntity(Payment payment) {
        return PaymentEntity.builder()
                .id(payment.getId())
                .orderId(payment.getOrderId())
                .customerId(payment.getCustomerId())
                .amount(payment.getAmount())
                .status(payment.getStatus().name())
                .paymentMethod(payment.getPaymentMethod())
                .transactionId(payment.getTransactionId())
                .failureReason(payment.getFailureReason())
                .createdAt(payment.getCreatedAt())
                .processedAt(payment.getProcessedAt())
                .build();
    }
}

