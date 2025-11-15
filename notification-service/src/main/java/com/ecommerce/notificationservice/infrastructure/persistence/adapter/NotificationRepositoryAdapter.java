package com.ecommerce.notificationservice.infrastructure.persistence.adapter;

import com.ecommerce.notificationservice.application.port.out.NotificationRepository;
import com.ecommerce.notificationservice.domain.model.Notification;
import com.ecommerce.notificationservice.domain.model.NotificationStatus;
import com.ecommerce.notificationservice.infrastructure.persistence.entity.NotificationEntity;
import com.ecommerce.notificationservice.infrastructure.persistence.repository.NotificationMongoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class NotificationRepositoryAdapter implements NotificationRepository {

    private final NotificationMongoRepository notificationMongoRepository;

    @Override
    public Mono<Notification> save(Notification notification) {
        NotificationEntity entity = toEntity(notification);
        return notificationMongoRepository.save(entity)
                .map(this::toDomain);
    }

    @Override
    public Flux<Notification> findByOrderId(UUID orderId) {
        return notificationMongoRepository.findByOrderId(orderId)
                .map(this::toDomain);
    }

    private Notification toDomain(NotificationEntity entity) {
        return Notification.builder()
                .id(entity.getNotificationId())
                .orderId(entity.getOrderId())
                .customerId(entity.getCustomerId())
                .type(entity.getType())
                .subject(entity.getSubject())
                .message(entity.getMessage())
                .channel(entity.getChannel())
                .status(NotificationStatus.valueOf(entity.getStatus()))
                .sentAt(entity.getSentAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    private NotificationEntity toEntity(Notification notification) {
        return NotificationEntity.builder()
                .id(UUID.randomUUID().toString())
                .notificationId(notification.getId())
                .orderId(notification.getOrderId())
                .customerId(notification.getCustomerId())
                .type(notification.getType())
                .subject(notification.getSubject())
                .message(notification.getMessage())
                .channel(notification.getChannel())
                .status(notification.getStatus().name())
                .sentAt(notification.getSentAt())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}

