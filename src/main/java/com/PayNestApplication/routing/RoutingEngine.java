package com.PayNestApplication.routing;

import java.util.List;

import com.PayNestApplication.providers.PaymentProvider;

public class RoutingEngine {
    RouteDecision decision =
        new RouteDecision(
                PaymentProvider.EFT,
                "Transaction amount exceeded threshold",
                List.of("AMOUNT_ROUTING_RULE"),
                false
        );
}
