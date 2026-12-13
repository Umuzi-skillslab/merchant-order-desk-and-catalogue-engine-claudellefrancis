package com.PayNestApplication.risk;

import com.PayNestApplication.domain.Transaction;

/**
 * Gives a risk level to each bank-scoped payment attempt. Implementations must be able to
 * explain the level from stated inputs.
 */
public abstract class RiskEvaluator {

    /**
     * @param transaction the attempt to score
     * @return the risk level for the attempt
     */
    public abstract RiskLevel evaluate(Transaction transaction);
}