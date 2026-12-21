package com.PayNestApplication.rules;

import com.PayNestApplication.config.RoutingConfig;
import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.PaymentProvider;

/**
 * Last-resort rule. Selects PAYFLEX only when the bank is supported,
 * no primary rail qualifies according to RoutingConfig, and PAYFLEX
 * is available.
 */
public class FallbackRule implements RoutingRule {
    public static final int PRIORITY = Integer.MAX_VALUE;

    private final RoutingConfig config;

    /**
     * @param config the policy holding the threshold, supported banks and rail availability
     */
    public FallbackRule(RoutingConfig config) {
        this.config = config;
    }

    @Override
    public int getPriority() {
        return PRIORITY;
    }

    /**
     * @param transaction the attempt being routed
     * @return {@code true} when the bank is supported, no primary rail qualifies and PAYFLEX is available
     */

    @Override
    public boolean matches(Transaction transaction) {
        return config.isSupportedBank(transaction.getBankIdentifier())
                && !config.isPrimaryRailQualified(transaction.getAmount())
                && config.isRailAvailable(PaymentProvider.PAYFLEX);
    }

    /** @return {@link PaymentProvider#PAYFLEX} */
    @Override
    public PaymentProvider selectProvider() {
        return PaymentProvider.PAYFLEX;
    }

    /** @return {@code true}, because this rule is the fallback */
    @Override
    public boolean isFallback() {
        return true;
    }

    /** @return {@code DEFAULT_FALLBACK_RULE} */
    @Override
    public String getRuleName() {
        return "DEFAULT_FALLBACK_RULE";
    }

    /**
     * @param transaction the attempt that matched
     * @return text stating that the bank is supported, no primary rail qualified and fallback was used
     */
    @Override
    public String getReason(Transaction transaction) {
        return "Bank " + transaction.getBankIdentifier()
        + " is supported but no primary rail qualified; PAYFLEX fallback used";
    }
}

