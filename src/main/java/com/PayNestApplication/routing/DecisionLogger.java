package com.PayNestApplication.routing;

import com.PayNestApplication.config.RoutingConfig;
import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.providers.BasePaymentProvider;

import java.util.Optional;

/**
 * Writes one structured line per routing decision to standard output, for audit review.
 */
public final class DecisionLogger {

    private DecisionLogger() {
    }

    /**
     * Logs the routing decison, including the selected upstream processor
     *
     * @param transaction the transaction that was routed
     * @param decision the routing decision
     * @param config the routing configuration containing processor mappings
     */
    public static void log(
            Transaction transaction,
            RouteDecision decision,
            RoutingConfig config) {

        String processorName = "NONE";

        if (decision.getProvider() !=null) {
            Optional<BasePaymentProvider> processor =
            config.getProcessor(decision.getProvider());

            processorName = processor.
            map(BasePaymentProvider::getName)
            .orElse("UNMAPPED");
        }

        System.out.println(
                "[ROUTING_DECISION] "
                        + "timestamp" + transaction.getTimestamp()
                        + "amount=" + transaction.getAmount()
                        + ", bank=" + transaction.getBankIdentifier()
                        + ", risk=" + decision.getRiskLevel()
                        + ", provider=" + decision.getProvider()
                        + ", processor=" + processorName
                        + ", fallback=" + decision.isFallback()
                        + ", reason=" + decision.getReason()
                        + ", rules=" + decision.getAppliedRules()
        );
    }
}