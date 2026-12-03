package com.PayNestApplication.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OrderTest {

    @Test

    void calculateTotalReturnsGrandTotal() {

        Customer customer =
                new Customer(1, "Claudelle", "claudelle.francis@umuzi.org");

        Order order =
                new Order(1, customer);

        Product monitor =
                new Product(1, "Monitor", 5000);

        Product iPad =
                new Product(2, "iPad", 15000);

        Product keyboard =
                new Product(3, "Keyboard", 500);

        order.addItem(monitor, 1);
        order.addItem(iPad, 1);
        order.addItem(keyboard, 1);

        assertEquals(20500, order.calculateTotal());

    }

    @Test
    void shouldRejectNegativePrice() {

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new Product(1, "Invalid Product", -100));

        assertEquals("Price cannot be negative", exception.getMessage());
    }

    @Test
    void shouldAllowPositivePrice() {
        Product product = new Product(1,
                "Keyboard",
                0.01);

        assertEquals(0.01, product.getPrice());
    }

    @Test void shouldAllowZeroPrice() {
        Product freeProduct = new Product(1, "Free Sample", 0);

        assertEquals(0, freeProduct.getPrice());
    }

    @Test
void shouldNotAllowProductWithNegativePriceToBeAddedToOrder() {

    Customer customer = new Customer(
            1,
            "Claudelle Francis",
            "claudelle.francis@umuzi.org"
    );

    Order order = new Order(1, customer);

    assertThrows(
            IllegalArgumentException.class,
            () -> {
                Product product =
                        new Product(1, "Invalid Product", -100);

                order.addItem(product, 1);
            }
    );
}

}