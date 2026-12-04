package com.PayNestApplication.risk;

import com.PayNestApplication.domain.Transaction;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

interface TransactionHistory {
    List<Transaction> getRecentTransactions(String bankIdentifier);
}

public class BasicRiskEvaluator {

    private final TransactionHistory history;

    public BasicRiskEvaluator(
            TransactionHistory history) {

        this.history = history;
    }

    public RiskLevel evaluate(
            Transaction transaction) {

        BigDecimal amount =
                transaction.getAmount();

        if (amount.compareTo(
                BigDecimal.valueOf(50000)) >= 0) {

            return RiskLevel.HIGH;
        }

        long recentCount =
                history.getRecentTransactions(
                        transaction.getBankIdentifier())
                        .stream()
                        .filter(t ->
                                t.getTimestamp()
                                        .isAfter(
                                                Instant.now()
                                                        .minus(
                                                                Duration.ofMinutes(30))))
                        .count();

        if (recentCount >= 5) {
            return RiskLevel.HIGH;
        }

        if (recentCount >= 3) {
            return RiskLevel.MEDIUM;
        }

        return RiskLevel.LOW;
    }
}