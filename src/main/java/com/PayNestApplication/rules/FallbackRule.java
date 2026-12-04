package com.PayNestApplication.rules;

import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.PaymentProvider;
import com.PayNestApplication.payment.PayflexPayment;

public class FallbackRule implements RoutingRule {

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE;
    }

    public boolean matches(Transaction transaction) {
        return true;
    }

    @Override
    public PaymentProvider selectProvider() {
        return PaymentProvider.values()[0];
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

