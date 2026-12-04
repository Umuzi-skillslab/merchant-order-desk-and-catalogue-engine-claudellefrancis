package com.PayNestApplication.risk;

import com.PayNestApplication.domain.Transaction;
import java.math.BigDecimal;

public class BasicRiskEvaluator
        implements RiskEvaluator {

    @Override
    public RiskLevel evaluate(
            Transaction transaction) {

        BigDecimal amount =
                transaction.getAmount();

        if (amount.compareTo(
                BigDecimal.valueOf(50000)) >= 0) {
            return RiskLevel.HIGH;
        }

        if (amount.compareTo(
                BigDecimal.valueOf(10000)) >= 0) {
            return RiskLevel.MEDIUM;
        }

        return RiskLevel.LOW;
    }
}