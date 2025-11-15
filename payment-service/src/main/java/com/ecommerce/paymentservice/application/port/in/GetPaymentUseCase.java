package com.ecommerce.paymentservice.application.port.in;

import com.ecommerce.paymentservice.application.dto.PaymentResponse;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface GetPaymentUseCase {
    Mono<PaymentResponse> getPaymentByOrderId(UUID orderId);
}

