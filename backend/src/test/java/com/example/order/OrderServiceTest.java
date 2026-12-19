package com.example.order;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private PaymentGateway gateway;

    private OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(gateway);
    }

    @Test
    void successfulCheckoutReturnsPaidAndCorrectTotal() {
        when(gateway.charge("C-1", 108.0)).thenReturn(true);

        Order order = service.checkout("C-1", 2, 60.0);

        assertEquals("PAID", order.getStatus());
        assertEquals(108.0, order.getTotal(), 0.0001);
        verify(gateway).charge("C-1", 108.0);
    }

    @Test
    void declinedPaymentReturnsFailed() {
        when(gateway.charge("C-2", 40.0)).thenReturn(false);

        Order order = service.checkout("C-2", 2, 20.0);

        assertEquals("FAILED", order.getStatus());
        assertEquals(40.0, order.getTotal(), 0.0001);
        verify(gateway).charge("C-2", 40.0);
    }

    @Test
    void missingCustomerIdIsRejectedWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout(null, 1, 10.0));
        assertThrows(IllegalArgumentException.class, () -> service.checkout("   ", 1, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void zeroQuantityIsRejectedWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout("C-1", 0, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void negativeQuantityIsRejectedWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout("C-1", -1, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void zeroOrNegativeUnitPriceIsRejectedWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class, () -> service.checkout("C-1", 1, 0.0));
        assertThrows(IllegalArgumentException.class, () -> service.checkout("C-1", 1, -2.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void subtotalExactly100DoesNotReceiveDiscount() {
        when(gateway.charge("C-100", 100.0)).thenReturn(true);

        Order order = service.checkout("C-100", 2, 50.0);

        assertEquals(100.0, order.getTotal(), 0.0001);
        verify(gateway).charge("C-100", 100.0);
    }

    @Test
    void subtotalAbove100ReceivesTenPercentDiscount() {
        when(gateway.charge("C-101", 99.0)).thenReturn(true);

        Order order = service.checkout("C-101", 2, 55.0);

        assertEquals(99.0, order.getTotal(), 0.0001);
        verify(gateway).charge("C-101", 99.0);
    }

    @Test
    void createdOrderCanBeFoundById() {
        when(gateway.charge("C-3", 25.0)).thenReturn(true);
        Order created = service.checkout("C-3", 1, 25.0);

        assertTrue(service.findById(created.getId()).isPresent());
        assertEquals(created, service.findById(created.getId()).orElseThrow());
        assertTrue(service.findById("unknown-id").isEmpty());
    }
}
