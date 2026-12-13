package com.PayNestApplication.risk;

import com.PayNestApplication.config.RoutingConfig;
import com.PayNestApplication.domain.Transaction;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

/**
 * Risk level from two inputs, both taken from {@link RoutingConfig}:
 * <ul>
 *   <li><b>Amount tier:</b> at or above the high threshold is HIGH; at or above the medium
 *       threshold is MEDIUM; otherwise LOW.</li>
 *   <li><b>Velocity:</b> if the same bank has at least {@code velocityLimit} attempts within
 *       {@code velocityWindow} ending at this attempt (including this one), the tier is
 *       raised one level, capped at HIGH.</li>
 * </ul>
 * Attempt history is kept in memory per bank and is recorded on each call to
 * {@link #evaluate(Transaction)}. Attempts older than the window are discarded.
 */
public class BasicRiskEvaluator extends RiskEvaluator {

    private final BigDecimal mediumThreshold;
    private final BigDecimal highThreshold;
    private final int velocityLimit;
    private final Duration velocityWindow;
    private final Map<String, Deque<Instant>> attemptsByBank = new HashMap<>();

    /** Uses the risk settings from {@link RoutingConfig#defaultConfig()}. */
    public BasicRiskEvaluator() {
        this(RoutingConfig.defaultConfig());
    }

    /**
     * @param config the policy holding the medium and high thresholds and the velocity settings
     */
    public BasicRiskEvaluator(RoutingConfig config) {
        this.mediumThreshold = config.getMediumRiskThreshold();
        this.highThreshold = config.getHighRiskThreshold();
        this.velocityLimit = config.getVelocityLimit();
        this.velocityWindow = config.getVelocityWindow();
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

        if (recordAndCountRecent(transaction) >= velocityLimit) {
            level = raise(level);
        }

        return level;
    }

    private RiskLevel amountTier(BigDecimal amount) {

        if (amount.compareTo(highThreshold) >= 0) {
            return RiskLevel.HIGH;
        }

        if (amount.compareTo(mediumThreshold) >= 0) {
            return RiskLevel.MEDIUM;
        }

        return RiskLevel.LOW;
    }

    /**
     * Records the attempt, discards history older than the window, and counts the attempts
     * in the window that are not after this one (including this attempt).
     */
    private int recordAndCountRecent(Transaction transaction) {

        Instant now = transaction.getTimestamp();
        Instant windowStart = now.minus(velocityWindow);

        Deque<Instant> attempts = attemptsByBank.computeIfAbsent(
                transaction.getBankIdentifier(), k -> new ArrayDeque<>());

        // Drop attempts that have fallen out of the window. Attempts arrive in time order,
        // so the oldest are at the front and can be removed from there.
        while (!attempts.isEmpty() && attempts.peekFirst().isBefore(windowStart)) {
            attempts.removeFirst();
        }

        attempts.addLast(now);

        // The window check is repeated here so the count stays correct even if an attempt
        // arrives out of order and is not at the front of the deque.
        int count = 0;
        for (Instant attempt : attempts) {
            if (!attempt.isBefore(windowStart) && !attempt.isAfter(now)) {
                count++;
            }
        }
        return count;
    }

    private static RiskLevel raise(RiskLevel level) {

        return switch (level) {
            case LOW -> RiskLevel.MEDIUM;
            case MEDIUM, HIGH -> RiskLevel.HIGH;
        };
    }
}