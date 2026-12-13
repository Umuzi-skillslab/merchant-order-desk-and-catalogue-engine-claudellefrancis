package com.PayNestApplication.rules;

import com.PayNestApplication.config.RoutingConfig;
import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.PaymentProvider;

/**
 * Last-resort rule. Selects PAYFLEX and sets {@code fallbackUsed} to {@code true}, but only when:
 * <ul>
 *   <li>the bank is supported,</li>
 *   <li>no primary rail qualifies (checked by {@code primaryRailQualifies}), and</li>
 *   <li>the PAYFLEX rail is available.</li>
 * </ul>
 * The engine's bank gate also rejects unsupported banks before this rule runs.
 */
public class FallbackRule extends AbstractRoutingRule {

    /** The lowest possible priority, so this rule runs last. */
    public static final int PRIORITY = Integer.MAX_VALUE;

    private final RoutingConfig config;

    /**
     * @param config the policy holding the threshold, supported banks and rail availability
     */
    public FallbackRule(RoutingConfig config) {
        super(PRIORITY);
        this.config = config;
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

     /**
     * Duplicates the primary eligibility conditions from {@code BankSupportRule} and
     * {@code AmountRoutingRule}, so the rule stays correct if the rule order changes.
     *
     * @param transaction the attempt being routed
     * @return {@code true} when CARD is available, or EFT is available and the amount is above the threshold
     */
    private boolean primaryRailQualifies(Transaction transaction) {
        boolean cardQualifies = config.isRailAvailable(PaymentProvider.CARD);
        boolean eftQualifies = transaction.getAmount().compareTo(config.getAmountThreshold()) > 0
            && config.isRailAvailable(PaymentProvider.EFT);
        return cardQualifies || eftQualifies;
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

