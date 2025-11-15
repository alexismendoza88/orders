package com.ecommerce.paymentservice.infrastructure.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table("payments")
public class PaymentEntity {
    @Id
    private UUID id;
    
    @Column("order_id")
    private UUID orderId;
    
    @Column("customer_id")
    private String customerId;
    
    @Column("amount")
    private BigDecimal amount;
    
    @Column("status")
    private String status;
    
    @Column("payment_method")
    private String paymentMethod;
    
    @Column("transaction_id")
    private String transactionId;
    
    @Column("failure_reason")
    private String failureReason;
    
    @Column("created_at")
    private LocalDateTime createdAt;
    
    @Column("processed_at")
    private LocalDateTime processedAt;
}

