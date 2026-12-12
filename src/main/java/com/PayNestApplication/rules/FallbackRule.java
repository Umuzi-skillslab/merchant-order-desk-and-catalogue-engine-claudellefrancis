package com.PayNestApplication.rules;

import com.PayNestApplication.config.RoutingConfig;
import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.PaymentProvider;

public class FallbackRule extends AbstractRoutingRule {

    public static final int PRIORITY = Integer.MAX_VALUE;

    private final RoutingConfig config;

    public FallbackRule(RoutingConfig config) {
        super(PRIORITY);
        this.config = config;
    }

    @Override
    public boolean matches(Transaction transaction) {
        return config.isSupportedBank(transaction.getBankIdentifier())
        && !primaryRailQualifies(transaction)
                && config.isRailAvailable(PaymentProvider.PAYFLEX);
    }

    private boolean primaryRailQualifies(Transaction transaction) {
        boolean cardQualifies = config.isRailAvailable(PaymentProvider.CARD);
        boolean eftQualifies = transaction.getAmount().compareTo(config.getAmountThreshold()) > 0
            && config.isRailAvailable(PaymentProvider.EFT);
        return cardQualifies || eftQualifies;
    }

    @Override
    public PaymentProvider selectProvider() {
        return PaymentProvider.PAYFLEX;
    }

    @Override
    public boolean isFallback() {
        return true;
    }

    @Override
    public String getRuleName() {
        return "DEFAULT_FALLBACK_RULE";
    }

    @Override
    public String getReason(Transaction transaction) {
        return "Bank " + transaction.getBankIdentifier()
        + " is supported but no primary rail qualified; PAYFLEX fallback used";
    }
}

