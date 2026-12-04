package com.PayNestApplication.rules;

import com.PayNestApplication.config.RoutingConfig;
import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.PaymentProvider;

public class BankSupportRule extends AbstractRoutingRule {

    private final RoutingConfig config;

    public BankSupportRule(RoutingConfig config) {
        super(2);
        this.config = config;
    }

    @Override
    public boolean matches(Transaction transaction) {

        return config.getSupportedBanks()
                .contains(transaction.getBankIdentifier());
    }

    @Override
    public PaymentProvider selectProvider() {
        return PaymentProvider.CARD;
    }

    @Override
    public String getReason() {
        return "Bank supported by configured provider";
    }

    @Override
    public String getRuleName() {
        return "BANK_SUPPORT_RULE";
    }
}