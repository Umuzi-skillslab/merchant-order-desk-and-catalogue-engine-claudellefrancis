package com.PayNestApplication.risk;

import com.PayNestApplication.domain.Transaction;

public abstract class RiskEvaluator {

    public abstract RiskLevel evaluate(Transaction transaction);
}