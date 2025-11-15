package com.ecommerce.notificationservice.application.port.out;

import com.ecommerce.notificationservice.domain.model.Notification;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface NotificationRepository {
    Mono<Notification> save(Notification notification);
    Flux<Notification> findByOrderId(UUID orderId);
}

