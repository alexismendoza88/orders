package com.ecommerce.notificationservice.application.port.in;

import com.ecommerce.notificationservice.application.dto.CreateNotificationCommand;
import reactor.core.publisher.Mono;

public interface CreateNotificationUseCase {
    Mono<Void> createNotification(CreateNotificationCommand command);
}

