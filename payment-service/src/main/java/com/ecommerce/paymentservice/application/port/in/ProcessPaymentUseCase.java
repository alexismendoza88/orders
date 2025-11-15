package com.ecommerce.paymentservice.application.port.in;

import com.ecommerce.paymentservice.application.dto.ProcessPaymentCommand;
import reactor.core.publisher.Mono;

public interface ProcessPaymentUseCase {
    Mono<Void> processPayment(ProcessPaymentCommand command);
}

