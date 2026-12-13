package com.PayNestApplication.rules;

import com.PayNestApplication.config.RoutingConfig;
import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.PaymentProvider;

/**
 * Priority 2. The primary card rule: selects CARD for a supported bank when the CARD rail is available.
 * The bank gate itself runs in {@code DefaultRoutingEngine} before any rule, so this rule does not
 * decide whether a bank is allowed.
 */
public class BankSupportRule extends AbstractRoutingRule {

     /** The priority of this rule. */
    public static final int PRIORITY = 2;

     /**
     * @param config the policy holding supported banks and rail availability
     */
    private final RoutingConfig config;

    public BankSupportRule(RoutingConfig config) {
        super(PRIORITY);
        this.config = config;
    }

    /**
     * @param transaction the attempt being routed
     * @return {@code true} when the bank is supported and the CARD rail is available
     */
    @Override
    public boolean matches(Transaction transaction) {

        return config.isSupportedBank(transaction.getBankIdentifier())
        && config.isRailAvailable(PaymentProvider.CARD);
    }

    /** @return {@link PaymentProvider#CARD} */
    @Override
    public PaymentProvider selectProvider() {
        return PaymentProvider.CARD;
    }

    /**
     * @param transaction the attempt that matched
     * @return text naming the bank and confirming that the CARD rail is available
     */
    @Override
    public String getReason(Transaction transaction) {
        return "Bank " + transaction.getBankIdentifier()
        + " is supported and CARD rail is available";
    }

    /** @return {@code BANK_SUPPORT_RULE} */
      @Override
    public String getRuleName() {
        return "BANK_SUPPORT_RULE";
    }
}