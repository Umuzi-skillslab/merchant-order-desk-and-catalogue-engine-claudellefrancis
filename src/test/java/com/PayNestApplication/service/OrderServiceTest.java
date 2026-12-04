package com.PayNestApplication.service;

import com.PayNestApplication.domain.Customer;
import com.PayNestApplication.domain.Order;
import com.PayNestApplication.domain.Product;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

public class OrderServiceTest {

    @Test
    void createOrderAddItemsAndCheckout() {
        Customer customer = new Customer(1, "Claudelle Francis", "claudelle.francis@umuzi.org");
        OrderService service = new OrderService();
        Order order = service.createOrder(1, customer);

        Product monitor = new Product(1, "Monitor", BigDecimal.valueOf(5000));
        service.addProductToOrder(order, monitor, 1);

        Product iPad = new Product(3, "iPad", BigDecimal.valueOf(15000));
        service.addProductToOrder(order, iPad, 4);

        Product keyboard = new Product(3, "Keyboard", BigDecimal.valueOf(500));
        service.addProductToOrder(order, keyboard, 3);

        assertEquals(3, order.getItems().size());
        assertEquals(BigDecimal.valueOf(66500), order.calculateTotal());

    }

    @Test void shouldStartWithEmptyOrder() {
        Customer customer = new Customer(1, "Claudelle Francis", "claudelle.francis@umuzi.org");

        Order order = new Order(1, customer);
        assertTrue(order.getItems().isEmpty());
        assertEquals(BigDecimal.ZERO, order.calculateTotal());
    }

    @Test
    void shouldRejectNegativePrice() {
        assertThrows(IllegalArgumentException.class,
            () -> new Product(1, "Invalid Product", BigDecimal.valueOf(-100)));
    }
}
