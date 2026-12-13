package com.PayNestApplication.payment;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import com.PayNestApplication.domain.Customer;
import com.PayNestApplication.domain.Order;
import com.PayNestApplication.domain.Product;

class PaymentMethodTest {

    private static Order createOrder() {

    Customer customer = new Customer(
        1,
        "Claudelle Francis",
        "claudelle.francis@umuzi.org"
    );

    Product product = new Product(
        1,
        "Monitor",
        new BigDecimal("5000.00")
    );

    Order order = new Order(1, customer);

    order.addItem(product, 1);

    return order;
}

    @Test
    void testCardPayment() {
        Order order = createOrder();
        PaymentMethod paymentMethod = new CardPayment(new BigDecimal("5000.00"));

        boolean result = order.checkout(paymentMethod);

        assertTrue(result);
        assertEquals("CARD", paymentMethod.getPaymentType());
    }

    @Test
    void testEftPayment() {
        Order order = createOrder();
        PaymentMethod paymentMethod = new EftPayment("EFT-REF-12345");

        boolean result = order.checkout(paymentMethod);

        assertTrue(result);
        assertEquals("EFT", paymentMethod.getPaymentType());
    }

    @Test
    void testWalletPayment() {
        Order order = createOrder();
        PaymentMethod paymentMethod = new WalletPayment(10000.00);

        boolean result = order.checkout(paymentMethod);

        assertTrue(result);
        assertEquals("WALLET", paymentMethod.getPaymentType());
    }

    @Test
    void testPayflexPayment() {
        Order order = createOrder();
        PaymentMethod paymentMethod = new PayflexPayment(5000.00);

        boolean result = order.checkout(paymentMethod);

        assertTrue(result);
        assertEquals("PAYFLEX", paymentMethod.getPaymentType());
    }

    @Test
void shouldReturnCorrectPayflexLabel() {
    PaymentMethod payment = new PayflexPayment(1000.00);

    assertEquals("[PAYFLEX]", payment.label());
}
}