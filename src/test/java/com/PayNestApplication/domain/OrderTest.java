package com.PayNestApplication.domain;

import org.junit.jupiter.api.Test;

import com.PayNestApplication.risk.BasicRiskEvaluator;
import com.PayNestApplication.risk.RiskLevel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.math.BigDecimal;
import java.time.Instant;

class OrderTest {

    @Test

    void calculateTotalReturnsGrandTotal() {

        Customer customer =
                new Customer(1, "Claudelle", "claudelle.francis@umuzi.org");

        Order order =
                new Order(1, customer);

        Product monitor =
                new Product(1, "Monitor", BigDecimal.valueOf(5000));

        Product iPad =
                new Product(2, "iPad", BigDecimal.valueOf(15000));

        Product keyboard =
                new Product(3, "Keyboard", BigDecimal.valueOf(500));

        order.addItem(monitor, 1);
        order.addItem(iPad, 1);
        order.addItem(keyboard, 1);

        assertEquals(BigDecimal.valueOf(20500), order.calculateTotal());

    }

    @Test
    void shouldRejectNegativePrice() {

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> new Product(1, "Invalid Product", BigDecimal.valueOf(-100)));

        assertEquals("Price cannot be negative", exception.getMessage());
    }

    @Test
    void shouldAllowPositivePrice() {
        Product product = new Product(1,
                "Keyboard",
                BigDecimal.ONE);

        assertEquals(BigDecimal.ONE, product.getPrice());
    }

    @Test void shouldAllowZeroPrice() {
        Product freeProduct = new Product(1, "Free Sample", BigDecimal.ZERO);

        assertEquals(BigDecimal.ZERO, freeProduct.getPrice());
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
                        new Product(1, "Invalid Product", BigDecimal.valueOf(-100));

                order.addItem(product, 1);
            }
    );
}

@Test
void shouldReturnHighRiskForLargeTransaction() {

    BasicRiskEvaluator evaluator =
            new BasicRiskEvaluator();

    Transaction transaction =
            new Transaction(
                    BigDecimal.valueOf(60000),
                    "ABSA",
                    Instant.now()
            );

    assertEquals(
            RiskLevel.HIGH,
            evaluator.evaluate(transaction)
    );
}

@Test
void shouldReturnMediumRiskForMediumTransaction() {

    BasicRiskEvaluator evaluator =
            new BasicRiskEvaluator();

    Transaction transaction =
            new Transaction(
                    BigDecimal.valueOf(20000),
                    "ABSA",
                    Instant.now()
            );

    assertEquals(
            RiskLevel.MEDIUM,
            evaluator.evaluate(transaction)
    );
}

@Test
void shouldReturnLowRiskForLowTransaction() {

    BasicRiskEvaluator evaluator =
            new BasicRiskEvaluator();

    Transaction transaction =
            new Transaction(
                    BigDecimal.valueOf(500),
                    "ABSA",
                    Instant.now()
            );

    assertEquals(
            RiskLevel.LOW,
            evaluator.evaluate(transaction)
    );
}

@Test
void shouldRaiseRiskOneLevelWhenBankVelocityReachesLimit() {

        BasicRiskEvaluator evaluator = new BasicRiskEvaluator();
        Instant start = Instant.parse("2026-12-09T10:00:00Z");

        evaluator.evaluate(new Transaction(BigDecimal.valueOf(500), "ABSA", start));
        evaluator.evaluate(new Transaction(BigDecimal.valueOf(500), "ABSA", start.plusSeconds(120)));
}

@Test
void shouldNotCountAttemptOutsideVelocityWindow() {
        BasicRiskEvaluator evaluator = new BasicRiskEvaluator();
        Instant start = Instant.parse("2026-12-09T10:00:00Z");

        evaluator.evaluate(new Transaction(BigDecimal.valueOf(500), "ABSA", start));
        evaluator.evaluate(new Transaction(BigDecimal.valueOf(500), "ABSA", start.plusSeconds(60)));

        assertEquals(RiskLevel.LOW,
                evaluator.evaluate(new Transaction(BigDecimal.valueOf(500), "ABSA", start.plusSeconds(60 * 12))));
}
}