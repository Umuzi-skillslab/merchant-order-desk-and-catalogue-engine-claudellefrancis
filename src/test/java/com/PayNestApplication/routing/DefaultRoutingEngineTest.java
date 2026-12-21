package com.PayNestApplication.routing;

import com.PayNestApplication.config.RoutingConfig;
import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.PaymentProvider;
import com.PayNestApplication.providers.ProviderA;
import com.PayNestApplication.providers.ProviderB;
import com.PayNestApplication.risk.BasicRiskEvaluator;
import com.PayNestApplication.risk.RiskLevel;
import com.PayNestApplication.rules.AmountRoutingRule;
import com.PayNestApplication.rules.BankSupportRule;
import com.PayNestApplication.rules.FallbackRule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Routing engine decisions (threshold 10000; supported banks ABSA, FNB).
 */
public class DefaultRoutingEngineTest {

    private static DefaultRoutingEngine engineFor(RoutingConfig config) {
        return new DefaultRoutingEngine(config, new BasicRiskEvaluator(config), List.of(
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
                new DefaultRoutingEngine(config, new BasicRiskEvaluator(config), List.of(
                        new AmountRoutingRule(config),
                        new AmountRoutingRule(config))));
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

        @Test
    void shouldReachPayflexFallbackWhenCardIsDownUnderDefaultMapping() {
        // Same mapping as RoutingConfig.defaultConfig(), with CARD's processor (Provider A) down.
        // PAYFLEX is on Provider B, so it stays available when CARD is down.
        RoutingConfig config = new RoutingConfig(
                new BigDecimal("10000"),
                Set.of("ABSA", "FNB"),
                Map.of(
                        PaymentProvider.CARD, new ProviderA(false),
                        PaymentProvider.EFT, new ProviderB(),
                        PaymentProvider.PAYFLEX, new ProviderB()));

        RouteDecision decision = engineFor(config).route(txn("500", "ABSA"));

        assertEquals(PaymentProvider.PAYFLEX, decision.getProvider());
        assertTrue(decision.isFallback());
    }

    @Test
    void shouldUseCustomRiskThresholdsInRouteDecision() {
        RoutingConfig config = new RoutingConfig(
            new BigDecimal("10000"),
            Set.of("ABSA"),
            Map.of(),
            new BigDecimal("100"),
            new BigDecimal("200"),
            3,
            java.time.Duration.ofMinutes(10));

    RouteDecision decision = engineFor(config).route(txn("150", "ABSA"));

    assertEquals(RiskLevel.MEDIUM, decision.getRiskLevel());
    }

    @Test
    void shouldCountAttemptsCorrectlyWhenTimestampsArriveOutOfOrder() {
        BasicRiskEvaluator evaluator = new BasicRiskEvaluator();
        Instant start = Instant.parse("2026-12-09T10:00:00Z");

        // The attempts arrive in a different order from their timestamps
        evaluator.evaluate(new Transaction(BigDecimal.valueOf(500), "ABSA", start.plusSeconds(240)));

        evaluator.evaluate(new Transaction(
            BigDecimal.valueOf(500), "ABSA", start));

        assertEquals(RiskLevel.MEDIUM,
            evaluator.evaluate(new Transaction(
                BigDecimal.valueOf(500), "ABSA", start.plusSeconds(120)))
        );
    }
}