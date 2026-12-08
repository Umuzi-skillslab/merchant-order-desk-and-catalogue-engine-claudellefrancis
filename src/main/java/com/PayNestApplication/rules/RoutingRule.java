package com.PayNestApplication.rules;

import com.PayNestApplication.providers.PaymentProvider;
import com.PayNestApplication.domain.Transaction;

public interface RoutingRule {

    int getPriority();

    boolean matches(Transaction transaction);

    PaymentProvider selectProvider();

    String getRuleName();

    String getReason(Transaction transaction);

    default boolean isFallback() {
        return false;
    }
}
