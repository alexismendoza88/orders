package com.ecommerce.orderservice.infrastructure.persistence.adapter;

import com.ecommerce.orderservice.domain.model.Order;
import com.ecommerce.orderservice.domain.model.OrderItem;
import com.ecommerce.orderservice.domain.model.OrderStatus;
import com.ecommerce.orderservice.domain.repository.OrderRepository;
import com.ecommerce.orderservice.infrastructure.persistence.entity.OrderEntity;
import com.ecommerce.orderservice.infrastructure.persistence.entity.OrderItemEntity;
import com.ecommerce.orderservice.infrastructure.persistence.repository.OrderItemR2dbcRepository;
import com.ecommerce.orderservice.infrastructure.persistence.repository.OrderR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepository {

    private final OrderR2dbcRepository orderR2dbcRepository;
    private final OrderItemR2dbcRepository orderItemR2dbcRepository;

    @Override
    public Mono<Order> save(Order order) {
        OrderEntity entity = toEntity(order);
        entity.setId(null);

        return orderR2dbcRepository.save(entity)
                .flatMap(savedEntity -> {
                    // Delete existing items for this order, then save new ones
                    return orderItemR2dbcRepository.findByOrderId(savedEntity.getId())
                            .collectList()
                            .flatMapMany(existingItems -> {
                                // Delete each existing item
                                return Flux.fromIterable(existingItems)
                                        .flatMap(orderItemR2dbcRepository::delete);
                            })
                            .then()
                            .thenMany(Flux.defer(() -> {
                                // Save new items
                                List<OrderItemEntity> itemEntities = order.getItems().stream()
                                        .map(item -> toItemEntity(item, savedEntity.getId()))
                                        .collect(Collectors.toList());
                                return orderItemR2dbcRepository.saveAll(itemEntities);
                            }))
                            .then(Mono.just(savedEntity));
                })
                .flatMap(this::toDomain);
    }

    @Override
    public Mono<Order> findById(UUID id) {
        return orderR2dbcRepository.findById(id)
                .flatMap(this::toDomain);
    }

    @Override
    public Flux<Order> findByCustomerId(String customerId, int page, int size) {
        int offset = page * size;
        return orderR2dbcRepository.findByCustomerId(customerId, size, offset)
                .flatMap(this::toDomain);
    }

    @Override
    public Mono<Boolean> existsById(UUID id) {
        return orderR2dbcRepository.existsById(id);
    }

    private Mono<Order> toDomain(OrderEntity entity) {
        return orderItemR2dbcRepository.findByOrderId(entity.getId())
                .collectList()
                .map(items -> {
                    List<OrderItem> domainItems = items.stream()
                            .map(this::toDomainItem)
                            .collect(Collectors.toList());
                    
                    Order order = new Order();
                    order.setId(entity.getId());
                    order.setCustomerId(entity.getCustomerId());
                    order.setStatus(OrderStatus.valueOf(entity.getStatus()));
                    order.setItems(domainItems);
                    order.setTotalAmount(entity.getTotalAmount());
                    order.setShippingAddress(entity.getShippingAddress());
                    order.setCreatedAt(entity.getCreatedAt());
                    order.setUpdatedAt(entity.getUpdatedAt());
                    return order;
                });
    }

    private OrderItem toDomainItem(OrderItemEntity entity) {
        return OrderItem.builder()
                .productId(entity.getProductId())
                .productName(entity.getProductName())
                .quantity(entity.getQuantity())
                .unitPrice(entity.getUnitPrice())
                .totalPrice(entity.getTotalPrice())
                .build();
    }

    private OrderEntity toEntity(Order order) {
        return OrderEntity.builder()
                .id(order.getId())
                .customerId(order.getCustomerId())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .shippingAddress(order.getShippingAddress())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    private OrderItemEntity toItemEntity(OrderItem item, UUID orderId) {
        return OrderItemEntity.builder()
                .id(null)
                .orderId(orderId)
                .productId(item.getProductId())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .totalPrice(item.getTotalPrice())
                .build();
    }
}

