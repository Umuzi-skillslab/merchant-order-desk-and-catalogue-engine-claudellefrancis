package com.PayNestApplication.rules;

import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.PaymentProvider;
import com.PayNestApplication.config.RoutingConfig;

public class AmountRoutingRule extends AbstractRoutingRule {

    public static final int PRIORITY = 1;

    private final RoutingConfig config;

    public AmountRoutingRule(RoutingConfig config) {
        super(PRIORITY);
        this.config = config;
    }

    @Override
    public boolean matches(Transaction transaction) {

        return config.isSupportedBank((transaction.getBankIdentifier())
    )           && transaction.getAmount().compareTo(config.        getAmountThreshold()) > 0
                && config.isRailAvailable(PaymentProvider.EFT);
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
    public String getReason(Transaction transaction) {

        return "Amount " + transaction.getAmount()
        + " exceeds high-value threshold " + config.getAmountThreshold()
        + " for supported bank " + transaction.getBankIdentifier()
        + "; EFT rail available" ;
    }
}