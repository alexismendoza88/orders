package com.ecommerce.paymentservice.infrastructure.web;

import com.ecommerce.paymentservice.application.dto.PaymentResponse;
import com.ecommerce.paymentservice.application.port.in.GetPaymentUseCase;
import com.ecommerce.paymentservice.application.port.in.RetryPaymentUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final GetPaymentUseCase getPaymentUseCase;
    private final RetryPaymentUseCase retryPaymentUseCase;

    @GetMapping("/{orderId}")
    public Mono<ResponseEntity<PaymentResponse>> getPaymentByOrderId(@PathVariable UUID orderId) {
        log.debug("GET /api/v1/payments/{}", orderId);
        return getPaymentUseCase.getPaymentByOrderId(orderId)
                .map(ResponseEntity::ok)
                .onErrorResume(IllegalArgumentException.class, error -> {
                    log.warn("Payment not found for order: {}", orderId);
                    return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
                })
                .onErrorResume(error -> {
                    log.error("Error fetching payment: {}", orderId, error);
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
                });
    }

    @PostMapping("/{orderId}/retry")
    public Mono<ResponseEntity<Void>> retryPayment(@PathVariable UUID orderId) {
        log.info("POST /api/v1/payments/{}/retry", orderId);
        return retryPaymentUseCase.retryPayment(orderId)
                .then(Mono.just(ResponseEntity.accepted().<Void>build()))
                .onErrorResume(IllegalArgumentException.class, error -> {
                    log.warn("Payment not found for order: {}", orderId);
                    return Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
                })
                .onErrorResume(IllegalStateException.class, error -> {
                    log.warn("Payment cannot be retried: {}", orderId);
                    return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).build());
                })
                .onErrorResume(error -> {
                    log.error("Error retrying payment: {}", orderId, error);
                    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
                });
    }
}

