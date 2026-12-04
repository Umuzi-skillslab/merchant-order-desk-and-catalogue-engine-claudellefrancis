package com.PayNestApplication.rules;

import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.PaymentProvider;
import com.PayNestApplication.config.RoutingConfig;

public class AmountRoutingRule extends AbstractRoutingRule {

    private final RoutingConfig config;

    public AmountRoutingRule(RoutingConfig config) {
        super(1);
        this.config = config;
    }

    @Override
    public boolean matches(Transaction transaction) {

        return transaction.getAmount()
                .compareTo(config.getAmountThreshold()) > 0;
    }

    @Override
    public PaymentProvider selectProvider() {

        return PaymentProvider.EFT;
    }

    @Override
    public String getRuleName() {

        return "AMOUNT_ROUTING_RULE";
    }

    @Override
    public String getReason() {

        return "High-value transaction routed to EFT provider";
    }
}