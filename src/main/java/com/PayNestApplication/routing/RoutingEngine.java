package com.PayNestApplication.routing;

import com.PayNestApplication.domain.Transaction;

/**
 * Decides which payment rail carries a transaction, and returns the decision with its audit trail.
 */
public interface RoutingEngine {

    /**
     * @param transaction the attempt to route
     * @return the decision: the chosen provider (or {@code null}), the reason,
     *         the rules checked in order, the fallback flag and the risk level
     */
    RouteDecision route(Transaction transaction);
}
