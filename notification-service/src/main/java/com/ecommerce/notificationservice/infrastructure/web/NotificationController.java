package com.ecommerce.notificationservice.infrastructure.web;

import com.ecommerce.notificationservice.application.dto.NotificationResponse;
import com.ecommerce.notificationservice.application.port.in.GetNotificationsUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final GetNotificationsUseCase getNotificationsUseCase;

    @GetMapping
    public Flux<NotificationResponse> getNotificationsByOrderId(@RequestParam UUID orderId) {
        log.debug("GET /api/v1/notifications?orderId={}", orderId);
        return getNotificationsUseCase.getNotificationsByOrderId(orderId);
    }
}

