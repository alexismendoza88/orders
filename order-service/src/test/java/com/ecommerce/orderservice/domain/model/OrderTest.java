package com.ecommerce.orderservice.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void testCreateOrder() {
        Order order = new Order();
        assertNotNull(order.getId());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertTrue(order.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, order.getTotalAmount());
    }

    @Test
    void testAddItem() {
        Order order = new Order();
        OrderItem item = OrderItem.of("product-1", "Laptop", 1, new BigDecimal("999.99"));
        
        order.addItem(item);
        
        assertEquals(1, order.getItems().size());
        assertEquals(new BigDecimal("999.99"), order.getTotalAmount());
    }

    @Test
    void testTransitionToConfirmed() {
        Order order = new Order();
        order.transitionTo(OrderStatus.CONFIRMED);
        
        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    }

    @Test
    void testInvalidTransition() {
        Order order = new Order();
        
        assertThrows(IllegalStateException.class, () -> {
            order.transitionTo(OrderStatus.PAID);
        });
    }

    @Test
    void testCancelPendingOrder() {
        Order order = new Order();
        order.cancel();
        
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void testCancelConfirmedOrder() {
        Order order = new Order();
        order.transitionTo(OrderStatus.CONFIRMED);
        order.cancel();
        
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void testCannotCancelPaidOrder() {
        Order order = new Order();
        order.transitionTo(OrderStatus.CONFIRMED);
        order.transitionTo(OrderStatus.PAYMENT_PROCESSING);
        order.transitionTo(OrderStatus.PAID);
        
        assertThrows(IllegalStateException.class, () -> {
            order.cancel();
        });
    }
}

