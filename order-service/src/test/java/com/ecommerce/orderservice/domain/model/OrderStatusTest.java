package com.ecommerce.orderservice.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderStatusTest {

    @Test
    void testPendingCanTransitionToConfirmed() {
        assertTrue(OrderStatus.PENDING.canTransitionTo(OrderStatus.CONFIRMED));
    }

    @Test
    void testPendingCanTransitionToCancelled() {
        assertTrue(OrderStatus.PENDING.canTransitionTo(OrderStatus.CANCELLED));
    }

    @Test
    void testPendingCannotTransitionToPaid() {
        assertFalse(OrderStatus.PENDING.canTransitionTo(OrderStatus.PAID));
    }

    @Test
    void testConfirmedCanCancel() {
        assertTrue(OrderStatus.CONFIRMED.canCancel());
    }

    @Test
    void testPendingCanCancel() {
        assertTrue(OrderStatus.PENDING.canCancel());
    }

    @Test
    void testPaidCannotCancel() {
        assertFalse(OrderStatus.PAID.canCancel());
    }
}

