package com.ecommerce.notificationservice.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateNotificationCommand {
    private UUID orderId;
    private String customerId;
    private String type;
    private String subject;
    private String message;
    private String channel;
}

