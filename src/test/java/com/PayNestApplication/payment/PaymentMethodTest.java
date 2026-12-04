
package com.PayNestApplication.payment;

import com.PayNestApplication.domain.Customer;
import com.PayNestApplication.domain.Order;
import com.PayNestApplication.domain.Product;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import java.math.BigDecimal;

class PaymentMethodTest {

    @Test
    void testCardPayment() {

        Order order = createOrder();

        PaymentMethod paymentMethod = new PaymentMethod() {
            @Override
            public boolean processPayment(double amount) {
                return true;
            }

            @Override
            public String getPaymentType() {
                return "CARD";
            }
        };

        boolean result = order.checkout(paymentMethod);

        assertTrue(result);
        assertEquals("CARD", paymentMethod.getPaymentType());
    }

    @Test
    void testWalletPayment() {

        Order order = createOrder();

        PaymentMethod paymentMethod = new PaymentMethod() {
            @Override
            public boolean processPayment(double amount) {
                return true;
            }

            @Override
            public String getPaymentType() {
                return "WALLET";
            }
        };

        boolean result = order.checkout(paymentMethod);

        assertTrue(result);
        assertEquals("WALLET", paymentMethod.getPaymentType());
    }

    @Test
    void testPayflexPayment() {
        Order order = createOrder();

        PaymentMethod paymentMethod = new PaymentMethod() {
            @Override
            public boolean processPayment(double amount) {
                return true;
            }

            @Override
            public String getPaymentType() {
                return "PAYFLEX";
            }
        };

        boolean result = order.checkout(paymentMethod);

        assertTrue(result);
        assertEquals("PAYFLEX", paymentMethod.getPaymentType());
    }

    @Test
    void testCorrectAmountPassedToPaymentMethod() {

        Order order = createOrder();

        RecordingPaymentMethod paymentMethod =
                new RecordingPaymentMethod();

        order.checkout(paymentMethod);

        assertEquals(order.calculateTotal().doubleValue(),
            paymentMethod.getReceivedAmount(), 0.001);
    }

    @Test
    void shouldMatchAmountRoutingRule() {

    }

    @Test
    void shouldMatchBankSupportRule() {

    }

    @Test
    void shouldUseFallbackRule() {

    }

    @Test
    void shouldLogRouteDecision() {

    }


    @Test
    void testFailedPayment() {

        Order order = createOrder();

        PaymentMethod paymentMethod = new FailedPaymentMethod();

        boolean result = order.checkout(paymentMethod);

        assertFalse(result);
    }

    @Test
void shouldPrintSuccessMessageAfterSuccessfulPayment() {

    Customer customer =
            new Customer(1, "Claudelle Francis",
                    "claudelle.francis@umuzi.org");

    Order order = new Order(1, customer);

    order.addItem(
            new Product(1, "Monitor", BigDecimal.valueOf(5000)),
            1
    );

    PaymentMethod paymentMethod = new PaymentMethod() {
        @Override
        public boolean processPayment(double amount) {
            return true;
        }

        @Override
        public String getPaymentType() {
            return "TEST";
        }
    };

    ByteArrayOutputStream output =
            new ByteArrayOutputStream();

    System.setOut(new PrintStream(output));

    order.checkout(paymentMethod);

    String consoleOutput = output.toString();

    assertTrue(
            consoleOutput.contains(
                    "ORDER COMPLETED SUCCESSFULLY!"
            )
    );
}


    private Order createOrder() {

        Customer customer = new Customer(
                1,
                "Claudelle Francis",
                "claudellefrancis@umuzi.org"
        );

        Product monitor = new Product(1, "Monitor", BigDecimal.valueOf(5000));
        Product keyboard = new Product(2, "Keyboard", BigDecimal.valueOf(500));

        Order order = new Order(1, customer);

        order.addItem(monitor, 2);
        order.addItem(keyboard, 3);

        return order;
    }

    private static class RecordingPaymentMethod
            implements PaymentMethod {

        private double receivedAmount;

        @Override
        public boolean processPayment(double amount) {

            receivedAmount = amount;

            return true;
        }

        @Override
        public String getPaymentType() {
            return "TEST";
        }

        public double getReceivedAmount() {
            return receivedAmount;
        }
    }

    private static class FailedPaymentMethod
            implements PaymentMethod {

        @Override
        public boolean processPayment(double amount) {
            return false;
        }

        @Override
        public String getPaymentType() {
            return "FAILED PAYMENT";
        }
    }
}
