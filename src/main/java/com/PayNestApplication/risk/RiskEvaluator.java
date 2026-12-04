package com.PayNestApplication.risk;

import com.PayNestApplication.domain.Transaction;

public interface RiskEvaluator {

    RiskLevel evaluate(Transaction transaction);
}
