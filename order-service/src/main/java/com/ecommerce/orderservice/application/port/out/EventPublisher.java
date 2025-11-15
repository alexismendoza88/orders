package com.ecommerce.orderservice.application.port.out;

import com.ecommerce.orderservice.domain.event.DomainEvent;
import reactor.core.publisher.Mono;

public interface EventPublisher {
    Mono<Void> publish(DomainEvent event);
}

