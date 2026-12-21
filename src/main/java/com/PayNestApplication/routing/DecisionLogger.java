package com.PayNestApplication.routing;

import com.PayNestApplication.domain.Transaction;

/**
 * Writes one structured line per routing decision to standard output, for audit review.
 * The line has the form {@code [ROUTING_DECISION] amount=..., bank=..., risk=..., provider=..., fallback=..., reason=..., rules=[...]}.
 */
public final class DecisionLogger {

    private DecisionLogger() {
    }

    /**
     * @param transaction the attempt that was routed
     * @param decision    the decision to write
     */
    public static void log(
            Transaction transaction,
            RouteDecision decision) {

        System.out.println(
                "[ROUTING_DECISION] "
                        + "timestamp" + transaction.getTimestamp()
                        + "amount=" + transaction.getAmount()
                        + ", bank=" + transaction.getBankIdentifier()
                        + ", risk=" + decision.getRiskLevel()
                        + ", provider=" + decision.getProvider()
                        + ", fallback=" + decision.isFallback()
                        + ", reason=" + decision.getReason()
                        + ", rules=" + decision.getAppliedRules()
        );
    }
}