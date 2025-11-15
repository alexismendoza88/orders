package com.ecommerce.notificationservice.application.mapper;

import com.ecommerce.notificationservice.application.dto.NotificationResponse;
import com.ecommerce.notificationservice.domain.model.Notification;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    NotificationMapper INSTANCE = Mappers.getMapper(NotificationMapper.class);

    NotificationResponse toResponse(Notification notification);
}

