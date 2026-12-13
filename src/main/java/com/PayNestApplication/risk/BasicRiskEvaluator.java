package com.PayNestApplication.risk;

import com.PayNestApplication.domain.Transaction;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

    /**
     * Risk level from two inputs:
     * <ul>
     *   <li><b>Amount tier:</b> an amount at or above the high threshold is HIGH; at or above the
     *       medium threshold is MEDIUM; otherwise LOW.</li>
     *   <li><b>Velocity:</b> if the same bank has at least {@code velocityLimit} attempts within
     *       {@code velocityWindow} ending at this attempt (including this one), the tier is raised
     *       one level, capped at HIGH.</li>
     * </ul>
     * Attempt history is kept in memory and is recorded on each call to {@link #evaluate(Transaction)}.*/
        public class BasicRiskEvaluator extends RiskEvaluator {

        /** Default medium threshold: 10 000. */
        public static final BigDecimal DEFAULT_MEDIUM_THRESHOLD = new BigDecimal("10000");

        /** Default high threshold: 50 000. */
        public static final BigDecimal DEFAULT_HIGH_THRESHOLD = new BigDecimal("50000");

        /** Default velocity limit: 3 attempts. */
        public static final int DEFAULT_VELOCITY_LIMIT = 3;

        /** Default velocity window: 10 minutes. */
        public static final Duration DEFAULT_VELOCITY_WINDOW = Duration.ofMinutes(10);

        private final BigDecimal mediumThreshold;
        private final BigDecimal highThreshold;
        private final int velocityLimit;
        private final Duration velocityWindow;
        private final Map<String, Deque<Instant>> attemptsByBank = new HashMap<>();

    /** Creates an evaluator with the default thresholds and velocity settings. */
        public BasicRiskEvaluator() {
            this(DEFAULT_MEDIUM_THRESHOLD, DEFAULT_HIGH_THRESHOLD, DEFAULT_VELOCITY_LIMIT, DEFAULT_VELOCITY_WINDOW);
        }

    /**
    * @param mediumThreshold the amount at or above which the tier is MEDIUM
    * @param highThreshold   the amount at or above which the tier is HIGH
    * @param velocityLimit   the number of attempts in the window that raises the tier
    * @param velocityWindow  the time window for counting attempts
    */
        public BasicRiskEvaluator(
            BigDecimal mediumThreshold,
            BigDecimal highThreshold,
            int velocityLimit,
            Duration velocityWindow) {

                this.mediumThreshold = mediumThreshold;
                this.highThreshold = highThreshold;
                this.velocityLimit = velocityLimit;
                this.velocityWindow = velocityWindow;
            }

    /**
     * Records this attempt in the bank's history, then returns its risk level.
     *
     * @param transaction the attempt to score
     * @return LOW, MEDIUM or HIGH, from the amount tier and the velocity check
     */
        @Override
        public RiskLevel evaluate(Transaction transaction) {

            RiskLevel level = amountTier(transaction.getAmount());

            int recent = recordAndCountRecent(transaction);
            if (recent >= velocityLimit) {
                level = raise(level);
            }

            return level;
        }

        private RiskLevel amountTier(BigDecimal amount) {

            if(amount.compareTo(highThreshold) >= 0) {
                return RiskLevel.HIGH;
            }

            if (amount.compareTo(mediumThreshold) >= 0) {
                return RiskLevel.MEDIUM;
            }

            return RiskLevel.LOW;
        }

        private int recordAndCountRecent(Transaction transaction) {

            Instant now = transaction.getTimestamp();
            Instant windowStart = now.minus(velocityWindow);

            Deque<Instant> attempts =
            attemptsByBank.computeIfAbsent(transaction.getBankIdentifier(), k -> new ArrayDeque<>());

            attempts.addLast(now);

            int count = 0;
            for (Instant attempt: attempts) {
                if (!attempt.isBefore(windowStart) && !attempt.isAfter(now)) {
                    count++;
                }
            }

            return count;
        }

        private static RiskLevel raise(RiskLevel level) {

            return switch(level) {
                case LOW -> RiskLevel.MEDIUM;
                case MEDIUM, HIGH -> RiskLevel.HIGH;
            };
        }
}