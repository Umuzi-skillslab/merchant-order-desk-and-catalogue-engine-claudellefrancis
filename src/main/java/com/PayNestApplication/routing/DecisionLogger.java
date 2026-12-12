package com.PayNestApplication.routing;

import com.PayNestApplication.domain.Transaction;

public final class DecisionLogger {

    private DecisionLogger() {
    }

    public static void log(
            Transaction transaction,
            RouteDecision decision) {

        System.out.println(
                "[ROUTING_DECISION] "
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