package com.PayNestApplication.rules;

import com.PayNestApplication.providers.PaymentProvider;
import com.PayNestApplication.domain.Transaction;

public class BankSupportRule extends AbstractRoutingRule {
    public BankSupportRule() {
        super(2);
    }

    @Override
    public PaymentProvider selectProvider() {
        return PaymentProvider.CARD;
    }

    @Override
    public boolean matches(Transaction transaction) {
        return true;
    }

    @Override
    public String getReason() {
        return "Bank support is required";
    }

    @Override
    public String getRuleName() {
        return "BankSupportRule";
    }
 }