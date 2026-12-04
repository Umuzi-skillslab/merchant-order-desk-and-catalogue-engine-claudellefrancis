package com.PayNestApplication.rules;

import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.PaymentProvider;

public class FallbackRule extends AbstractRoutingRule {

    public FallbackRule() {
        super(Integer.MAX_VALUE);
    }

    @Override
    public boolean matches(Transaction transaction) {
        return true;
    }

    @Override
    public PaymentProvider selectProvider() {
        return PaymentProvider.PAYFLEX;
    }

    @Override
    public String getRuleName() {
        return "DEFAULT_FALLBACK_RULE";
    }

    @Override
    public String getReason() {
        return "No specialised rule matched";
    }
}

