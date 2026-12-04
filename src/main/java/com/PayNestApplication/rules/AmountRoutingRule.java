package com.PayNestApplication.rules;

import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.PaymentProvider;

import java.math.BigDecimal;

public class AmountRoutingRule extends AbstractRoutingRule {

    public AmountRoutingRule() {
        super(1);
    }

    @Override
    public boolean matches(Transaction transaction) {

        return transaction.getAmount()
                .compareTo(BigDecimal.valueOf(10000)) > 0;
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