package com.PayNestApplication.risk;

import com.PayNestApplication.domain.Transaction;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class BasicRiskEvaluator
        extends RiskEvaluator {

            public static final BigDecimal DEFAULT_MEDIUM_THRESHOLD = new BigDecimal("10000");
            public static final BigDecimal DEFAULT_HIGH_THRESHOLD = new BigDecimal("50000");
            public static final int DEFAULT_VELOCITY_LIMIT = 3;
            public static final Duration DEFAULT_VELOCITY_WINDOW = Duration.ofMinutes(10);

            private final BigDecimal mediumThreshold;
            private final BigDecimal highTreshold;
            private final int velocityLimit;
            private final Duration velocityWindow;
            private final Map<String, Deque<Instant>> attemptsByBank = new HashMap<>();

            public BasicRiskEvaluator() {
                this(DEFAULT_MEDIUM_THRESHOLD, DEFAULT_HIGH_THRESHOLD, DEFAULT_VELOCITY_LIMIT, DEFAULT_VELOCITY_WINDOW);
            }

            public BasicRiskEvaluator(
                BigDecimal mediumThreshold,
                BigDecimal highThreshold,
                int velocityLimit,
                Duration velocityWindow) {

                    this.mediumThreshold = mediumThreshold;
                    this.highTreshold = highThreshold;
                    this.velocityLimit = velocityLimit;
                    this.velocityWindow = velocityWindow;
                }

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

                    if(amount.compareTo(highTreshold) >= 0) {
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

                public static RiskLevel raise(RiskLevel level) {

                    return switch(level) {
                        case LOW -> RiskLevel.MEDIUM;
                        case MEDIUM, HIGH -> RiskLevel.HIGH;
                    };
                }
}