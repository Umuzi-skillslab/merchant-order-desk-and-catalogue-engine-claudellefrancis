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

    // ---- Routing engine decisions (threshold 10000; supported banks ABSA, FNB) ----

    private static DefaultRoutingEngine engineFor(RoutingConfig config) {
        return new DefaultRoutingEngine(config, new BasicRiskEvaluator(), List.of(
                new AmountRoutingRule(config),
                new BankSupportRule(config),
                new FallbackRule(config)));
    }

    private static Transaction txn(String amount, String bank) {
        return new Transaction(new BigDecimal(amount), bank, Instant.now());
    }

    @Test
    void shouldRouteLowAmountSupportedBankToCard() {
        RouteDecision decision = engineFor(RoutingConfig.defaultConfig())
                .route(txn("500", "ABSA"));

        assertEquals(PaymentProvider.CARD, decision.getProvider());
        assertFalse(decision.isFallback());
        assertEquals(RiskLevel.LOW, decision.getRiskLevel());
        assertEquals(List.of("BANK_SUPPORT_GATE", "AMOUNT_ROUTING_RULE", "BANK_SUPPORT_RULE"),
                decision.getAppliedRules());
    }

    @Test
    void shouldRouteHighAmountSupportedBankToEft() {
        RouteDecision decision = engineFor(RoutingConfig.defaultConfig())
                .route(txn("25000", "FNB"));

        assertEquals(PaymentProvider.EFT, decision.getProvider());
        assertFalse(decision.isFallback());
        assertEquals(RiskLevel.MEDIUM, decision.getRiskLevel());
        assertEquals(List.of("BANK_SUPPORT_GATE", "AMOUNT_ROUTING_RULE"),
                decision.getAppliedRules());
    }

    @Test
    void shouldRejectUnsupportedBankBeforeAnyRule() {
        RouteDecision decision = engineFor(RoutingConfig.defaultConfig())
                .route(txn("25000", "BANK_Z"));

        assertNull(decision.getProvider());
        assertFalse(decision.isFallback());
        assertEquals(RiskLevel.MEDIUM, decision.getRiskLevel());
        assertTrue(decision.getReason().contains("BANK_Z"));
        assertEquals(List.of("BANK_SUPPORT_GATE"), decision.getAppliedRules());
    }

    @Test
    void shouldUseFallbackOnlyWhenNoPrimaryRailQualifies() {
        RoutingConfig config = new RoutingConfig(
                new BigDecimal("10000"),
                Set.of("ABSA", "FNB"),
                Map.of(
                        PaymentProvider.CARD, new ProviderA(false),
                        PaymentProvider.EFT, new ProviderB(true),
                        PaymentProvider.PAYFLEX, new ProviderB(true)));

        RouteDecision decision = engineFor(config).route(txn("500", "ABSA"));

        assertEquals(PaymentProvider.PAYFLEX, decision.getProvider());
        assertTrue(decision.isFallback());
        assertTrue(decision.getReason().contains("fallback used"));
        assertEquals(List.of("BANK_SUPPORT_GATE", "AMOUNT_ROUTING_RULE",
                "BANK_SUPPORT_RULE", "DEFAULT_FALLBACK_RULE"), decision.getAppliedRules());
    }

    @Test
    void shouldReturnNoProviderWhenEveryRailIsUnavailable() {
        RoutingConfig config = new RoutingConfig(
                new BigDecimal("10000"),
                Set.of("ABSA", "FNB"),
                Map.of(
                        PaymentProvider.CARD, new ProviderA(false),
                        PaymentProvider.EFT, new ProviderB(false),
                        PaymentProvider.PAYFLEX, new ProviderA(false)));

        RouteDecision decision = engineFor(config).route(txn("25000", "ABSA"));

        assertNull(decision.getProvider());
        assertFalse(decision.isFallback());
        assertTrue(decision.getReason().contains("no rail qualified"));
    }

    @Test
    void shouldRejectDuplicateRoutingPriorities() {
        RoutingConfig config = RoutingConfig.defaultConfig();

        assertThrows(IllegalArgumentException.class, () ->
                new DefaultRoutingEngine(config, new BasicRiskEvaluator(), List.of(
                        new AmountRoutingRule(config),
                        new AmountRoutingRule(config))));
    }

    @Test
    void shouldReturnCorrectPayflexLabel() {
        PaymentMethod payment = new PayflexPayment(1000.00);

        assertEquals("[PAYFLEX]", payment.label());
    }

    @Test
    void shouldRecordHighRiskOnDecisionForLargeAmount() {
        RouteDecision decision = engineFor(RoutingConfig.defaultConfig()).route(txn("60000", "ABSA"));

        assertEquals(RiskLevel.HIGH, decision.getRiskLevel());
    }

    @Test
void fallbackRuleDoesNotMatchWhenCardQualifies() {
    RoutingConfig config = RoutingConfig.defaultConfig(); // CARD and PAYFLEX both available
    FallbackRule rule = new FallbackRule(config);

    assertFalse(rule.matches(txn("500", "ABSA")));
}
}