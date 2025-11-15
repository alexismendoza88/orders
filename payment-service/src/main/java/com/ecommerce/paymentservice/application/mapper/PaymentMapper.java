package com.ecommerce.paymentservice.application.mapper;

import com.ecommerce.paymentservice.application.dto.PaymentResponse;
import com.ecommerce.paymentservice.domain.model.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface PaymentMapper {
    PaymentMapper INSTANCE = Mappers.getMapper(PaymentMapper.class);

    PaymentResponse toResponse(Payment payment);
}

