package com.PayNestApplication.rules;

import com.PayNestApplication.providers.PaymentProvider;
import com.PayNestApplication.domain.Transaction;

/**
 * One routing rule. The engine runs rules in ascending priority order and uses the
 * first rule whose {@link #matches(Transaction)} returns {@code true}.
 */

public interface RoutingRule {

    /**
     * @return the rule's priority; lower numbers run first. Priorities must be unique within one engine.
     */
    int getPriority();

    /**
     * Decides whether this rule applies to the transaction.
     *
     * @param transaction the attempt being routed
     * @return {@code true} when this rule should select its provider
     */
    boolean matches(Transaction transaction);

    /** @return the payment rail this rule selects when it matches */
    PaymentProvider selectProvider();

    /** @return a stable identifier for audit logs, for example {@code AMOUNT_ROUTING_RULE} */
    String getRuleName();

    /**
     * @param transaction the attempt that matched
     * @return a human-readable reason naming the inputs that made the rule match
     */
    String getReason(Transaction transaction);

    /**
     * @return {@code true} only for a rule that selects a fallback provider; defaults to {@code false}
     */
    default boolean isFallback() {
        return false;
    }
}
