package com.PayNestApplication.routing;

import com.PayNestApplication.domain.Transaction;

public interface RoutingEngine {
    RouteDecision route(Transaction transaction);
}
