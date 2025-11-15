package com.ecommerce.notificationservice.application.port.in;

import com.ecommerce.notificationservice.application.dto.NotificationResponse;
import reactor.core.publisher.Flux;

import java.util.UUID;

public interface GetNotificationsUseCase {
    Flux<NotificationResponse> getNotificationsByOrderId(UUID orderId);
}

