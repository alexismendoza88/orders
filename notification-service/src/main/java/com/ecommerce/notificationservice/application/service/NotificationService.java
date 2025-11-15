package com.ecommerce.notificationservice.application.service;

import com.ecommerce.notificationservice.application.dto.CreateNotificationCommand;
import com.ecommerce.notificationservice.application.dto.NotificationResponse;
import com.ecommerce.notificationservice.application.mapper.NotificationMapper;
import com.ecommerce.notificationservice.application.port.in.CreateNotificationUseCase;
import com.ecommerce.notificationservice.application.port.in.GetNotificationsUseCase;
import com.ecommerce.notificationservice.application.port.out.NotificationRepository;
import com.ecommerce.notificationservice.domain.model.Notification;
import com.ecommerce.notificationservice.domain.model.NotificationStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService implements GetNotificationsUseCase, CreateNotificationUseCase {

    private final NotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    @Override
    public Flux<NotificationResponse> getNotificationsByOrderId(UUID orderId) {
        log.debug("Fetching notifications for order: {}", orderId);
        return notificationRepository.findByOrderId(orderId)
                .map(notificationMapper::toResponse);
    }

    @Override
    public Mono<Void> createNotification(CreateNotificationCommand command) {
        log.info("Creating notification for order: {}, type: {}", command.getOrderId(), command.getType());
        
        Notification notification = Notification.builder()
                .id(UUID.randomUUID())
                .orderId(command.getOrderId())
                .customerId(command.getCustomerId())
                .type(command.getType())
                .subject(command.getSubject())
                .message(command.getMessage())
                .channel(command.getChannel())
                .status(NotificationStatus.SENT)
                .sentAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();
        
        return notificationRepository.save(notification)
                .doOnSuccess(n -> log.info("Notification created successfully: {}", n.getId()))
                .doOnError(error -> log.error("Error creating notification", error))
                .then();
    }
}

