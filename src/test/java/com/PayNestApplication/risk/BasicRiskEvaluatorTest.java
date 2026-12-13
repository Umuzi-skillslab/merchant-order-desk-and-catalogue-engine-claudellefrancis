package com.PayNestApplication.risk;

public class BasicRiskEvaluatorTest {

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

@Test
void shouldReturnMediumRiskAtExactlyTheMediumThreshold() {
    BasicRiskEvaluator evaluator = new BasicRiskEvaluator();

    assertEquals(RiskLevel.MEDIUM,
            evaluator.evaluate(new Transaction(new BigDecimal("10000"), "ABSA", Instant.now())));
}

@Test
void shouldReturnLowRiskJustBelowTheMediumThreshold() {
    BasicRiskEvaluator evaluator = new BasicRiskEvaluator();

    assertEquals(RiskLevel.LOW,
            evaluator.evaluate(new Transaction(new BigDecimal("9999.99"), "ABSA", Instant.now())));
}

@Test
void shouldReturnHighRiskAtExactlyTheHighThreshold() {
    BasicRiskEvaluator evaluator = new BasicRiskEvaluator();

    assertEquals(RiskLevel.HIGH,
            evaluator.evaluate(new Transaction(new BigDecimal("50000"), "ABSA", Instant.now())));
}

@Test
void shouldReturnMediumRiskJustBelowTheHighThreshold() {
    BasicRiskEvaluator evaluator = new BasicRiskEvaluator();

    assertEquals(RiskLevel.MEDIUM,
            evaluator.evaluate(new Transaction(new BigDecimal("49999.99"), "ABSA", Instant.now())));
}

@Test
void shouldCountAnAttemptExactlyAtTheWindowEdge() {
    // The first attempt is exactly 10 minutes old, so it is still inside the window.
    BasicRiskEvaluator evaluator = new BasicRiskEvaluator();
    Instant start = Instant.parse("2026-12-08T10:00:00Z");

    evaluator.evaluate(new Transaction(BigDecimal.valueOf(500), "ABSA", start));
    evaluator.evaluate(new Transaction(BigDecimal.valueOf(500), "ABSA", start.plusSeconds(60)));

    assertEquals(RiskLevel.MEDIUM,
            evaluator.evaluate(new Transaction(BigDecimal.valueOf(500), "ABSA", start.plusSeconds(600))));
}

@Test
void shouldUseThresholdsFromRoutingConfig() {
    // Custom thresholds: MEDIUM from 100, HIGH from 200.
    RoutingConfig config = new RoutingConfig(
            new BigDecimal("10000"),
            Set.of("ABSA"),
            Map.of(),
            new BigDecimal("100"),
            new BigDecimal("200"),
            3,
            Duration.ofMinutes(10));

    BasicRiskEvaluator evaluator = new BasicRiskEvaluator(config);

    assertEquals(RiskLevel.MEDIUM,
            evaluator.evaluate(new Transaction(new BigDecimal("150"), "ABSA", Instant.now())));
    assertEquals(RiskLevel.HIGH,
            evaluator.evaluate(new Transaction(new BigDecimal("200"), "FNB", Instant.now())));
}