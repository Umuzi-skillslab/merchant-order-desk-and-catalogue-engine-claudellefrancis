package com.PayNestApplication.payment;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import com.PayNestApplication.config.RoutingConfig;
import com.PayNestApplication.domain.Customer;
import com.PayNestApplication.domain.Order;
import com.PayNestApplication.domain.Product;
import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.PaymentProvider;
import com.PayNestApplication.providers.ProviderA;
import com.PayNestApplication.providers.ProviderB;
import com.PayNestApplication.risk.RiskLevel;
import com.PayNestApplication.risk.BasicRiskEvaluator;
import com.PayNestApplication.rules.AmountRoutingRule;
import com.PayNestApplication.rules.BankSupportRule;
import com.PayNestApplication.rules.FallbackRule;
import com.PayNestApplication.routing.DefaultRoutingEngine;
import com.PayNestApplication.routing.RouteDecision;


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

    
}