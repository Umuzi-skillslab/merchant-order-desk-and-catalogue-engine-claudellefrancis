package com.PayNestApplication.app;

import com.PayNestApplication.config.RoutingConfig;
import com.PayNestApplication.domain.Customer;
import com.PayNestApplication.domain.Order;
import com.PayNestApplication.domain.Product;
import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.payment.CardPayment;
import com.PayNestApplication.payment.EftPayment;
import com.PayNestApplication.payment.PaymentMethod;
import com.PayNestApplication.payment.PayflexPayment;
import com.PayNestApplication.providers.PaymentProvider;
import com.PayNestApplication.providers.ProviderA;
import com.PayNestApplication.providers.ProviderB;
import com.PayNestApplication.risk.BasicRiskEvaluator;
import com.PayNestApplication.routing.DefaultRoutingEngine;
import com.PayNestApplication.routing.RouteDecision;
import com.PayNestApplication.rules.AmountRoutingRule;
import com.PayNestApplication.rules.BankSupportRule;
import com.PayNestApplication.rules.FallbackRule;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Entry point for the PayNest application.
 *
 * Demonstrates customer orders, payment processing,
 * transaction routing, and risk evaluation.
 *
 * The application uses sample data to demonstrate
 * its functionality.
 *
 * @author Claudelle Francis
 * @version 1.0
 */
public class PayNestApplication {

    /** Credit available on the demo PAYFLEX account (placeholder). */
    private static final BigDecimal PAYFLEX_CREDIT_LIMIT = new BigDecimal("100000");

    /** Maximum amount for one demo card payment (placeholder). */
    private static final BigDecimal CARD_LIMIT_PER_PAYMENT = new BigDecimal("50000");

    /** Bank of the customer placing this order (placeholder; Customer has no bank yet). */
    private static final String CUSTOMER_BANK = "ABSA";

    public static void main(String[] args) {

        // Create products
        Product monitor = new Product(1, "Monitor", new BigDecimal("5000"));
        Product iPad = new Product(2, "iPad", new BigDecimal("15000"));
        Product keyboard = new Product(3, "Keyboard", new BigDecimal("500"));

        // Create customer
        Customer customer = new Customer(1001, "Claudelle Francis", "claudellefrancis@umuzi.org");

        // Create order
        Order order = new Order(1, customer);

        // Add products to order
        order.addItem(monitor, 1);
        order.addItem(iPad, 4);
        order.addItem(keyboard, 3);

        // Print invoice
        order.printSummary();

        // Routing and risk demonstration
        runRoutingDemo();

        // Route the order itself, then pay with the provider the engine chose
        RoutingConfig config = RoutingConfig.defaultConfig();
        Transaction orderTransaction = new Transaction(order.calculateTotal(), CUSTOMER_BANK, Instant.now());
        RouteDecision decision = demoEngine(config).route(orderTransaction);

        if (decision.getProvider() == null) {
            System.out.println("ORDER NOT ROUTED: " + decision.getReason());
            return;
        }

        PaymentMethod paymentMethod = paymentFor(decision.getProvider(), order);

        order.checkout(paymentMethod);
    }

    /**
     * Creates the payment method for the provider the routing engine selected.
     */
    private static PaymentMethod paymentFor(PaymentProvider provider, Order order) {
        return switch (provider) {
            case CARD -> new CardPayment(CARD_LIMIT_PER_PAYMENT);
            case EFT -> new EftPayment("ORDER-" + order.getFormattedId());
            case PAYFLEX -> new PayflexPayment(PAYFLEX_CREDIT_LIMIT.doubleValue());
            case WALLET -> throw new IllegalStateException("WALLET is not routed");
        };
    }

    /**
     * Runs four routing scenarios with the placeholder policy and prints each outcome.
     * Each decision is also written to the audit log by {@code DecisionLogger}.
     */
    private static void runRoutingDemo() {

        System.out.println();
        System.out.println("========== PAYMENT ROUTING DEMO ==========");

        RoutingConfig config = RoutingConfig.defaultConfig();

        printScenario("LOW-VALUE TRANSACTION", demoEngine(config), "500", "ABSA");
        printScenario("HIGH-VALUE TRANSACTION", demoEngine(config), "25000", "FNB");
        printScenario("UNSUPPORTED BANK", demoEngine(config), "500", "NEDBANK");

        // CARD is down and PAYFLEX is up, so a small amount can only reach PAYFLEX through fallback.
        RoutingConfig degraded = new RoutingConfig(
                new BigDecimal("10000"),
                Set.of("ABSA", "FNB"),
                Map.of(
                        PaymentProvider.CARD, new ProviderA(false),
                        PaymentProvider.EFT, new ProviderB(true),
                        PaymentProvider.PAYFLEX, new ProviderB(true)));

        printScenario("FALLBACK TRANSACTION", demoEngine(degraded), "500", "ABSA");
    }

    /**
     * Builds the routing engine with the three rules, wired to the given policy.
     */
    private static DefaultRoutingEngine demoEngine(RoutingConfig config) {
        return new DefaultRoutingEngine(config, new BasicRiskEvaluator(config), List.of(
                new AmountRoutingRule(config),
                new BankSupportRule(config),
                new FallbackRule(config)));
    }

    /**
     * Routes one transaction and prints a readable summary of the outcome.
     */
    private static void printScenario(String title, DefaultRoutingEngine engine, String amount, String bank) {

        Transaction transaction = new Transaction(new BigDecimal(amount), bank, Instant.now());

        System.out.println();
        System.out.println("--- " + title + " ---");
        System.out.println("Transaction amount: R" + amount);
        System.out.println("Bank: " + bank);

        // The engine writes the [ROUTING_DECISION] audit line here
        RouteDecision decision = engine.route(transaction);

        System.out.println("Risk level: " + decision.getRiskLevel());
        System.out.println("Provider: " + (decision.getProvider() == null ? "NONE" : decision.getProvider()));
        System.out.println("Fallback used: " + decision.isFallback());
        System.out.println("Reason: " + decision.getReason());
    }
}