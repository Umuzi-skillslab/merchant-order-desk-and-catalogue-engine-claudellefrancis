package com.PayNestApplication.rules;

import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.PaymentProvider;
import com.PayNestApplication.config.RoutingConfig;

/**
 * Priority 1. Selects EFT for a high-value payment from a supported bank, when the
 * amount is strictly above the configured threshold and the EFT rail is available.
 */
public class AmountRoutingRule extends AbstractRoutingRule {

    /** The priority of this rule; the lowest number, so it runs first. */
    public static final int PRIORITY = 1;

    private final RoutingConfig config;

    /**
     * @param config the policy holding the threshold, supported banks and rail availability
     */
    public AmountRoutingRule(RoutingConfig config) {
        super(PRIORITY);
        this.config = config;
    }

    /**
     * Matches when the bank is supported, the amount is strictly above the threshold
     * and EFT is available. An amount equal to the threshold does not match.
     *
     * @param transaction the attempt being routed
     * @return {@code true} when all three conditions hold
     */
    @Override
    public boolean matches(Transaction transaction) {

        return config.isSupportedBank((transaction.getBankIdentifier())
    )           && transaction.getAmount().compareTo(config.        getAmountThreshold()) > 0
                && config.isRailAvailable(PaymentProvider.EFT);
    }

    /** @return {@link PaymentProvider#EFT} */
    @Override
    public PaymentProvider selectProvider() {

        return PaymentProvider.EFT;
    }

    /** @return {@code AMOUNT_ROUTING_RULE} */
    @Override
    public String getRuleName() {

        return "AMOUNT_ROUTING_RULE";
    }

    /**
     * @param transaction the attempt that matched
     * @return text naming the amount, the threshold and the bank
     */
    @Override
    public String getReason(Transaction transaction) {

        return "Amount " + transaction.getAmount()
        + " exceeds high-value threshold " + config.getAmountThreshold()
        + " for supported bank " + transaction.getBankIdentifier()
        + "; EFT rail available" ;
    }
}