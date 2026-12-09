package com.PayNestApplication.rules;

import com.PayNestApplication.config.RoutingConfig;
import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.PaymentProvider;

public class BankSupportRule extends AbstractRoutingRule {

    public static final int PRIORITY = 2;

    private final RoutingConfig config;

    public BankSupportRule(RoutingConfig config) {
        super(PRIORITY);
        this.config = config;
    }

    @Override
    public boolean matches(Transaction transaction) {

        return config.getSupportedBanks().contains(transaction.getBankIdentifier())
                && config.isRailAvailable(PaymentProvider.CARD);
    }

    @Override
    public PaymentProvider selectProvider() {
        return PaymentProvider.CARD;
    }

    @Override
    public String getReason(Transaction transaction) {
        return "Bank " + transaction.getBankIdentifier()
        + " is supported and CARD rail is available";
    }

      @Override
    public String getRuleName() {
        return "BANK_SUPPORT_RULE";
    }
}