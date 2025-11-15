package com.ecommerce.notificationservice.infrastructure.persistence.repository;

import com.ecommerce.notificationservice.infrastructure.persistence.entity.NotificationEntity;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.util.UUID;

@Repository
public interface NotificationMongoRepository extends ReactiveMongoRepository<NotificationEntity, String> {
    Flux<NotificationEntity> findByOrderId(UUID orderId);
}

