package com.PayNestApplication.routing;

import com.PayNestApplication.rules.FallbackRule;
import com.PayNestApplication.rules.RoutingRule;
import com.PayNestApplication.domain.Transaction;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DefaultRoutingEngine implements RoutingEngine {

    private final List<RoutingRule> rules;

    public DefaultRoutingEngine(List<RoutingRule> rules) {

        this.rules = rules.stream()
                .sorted(Comparator.comparingInt(RoutingRule::getPriority))
                .toList();
    }

    @Override
    public RouteDecision route(Transaction transaction) {

        List<String> appliedRules = new ArrayList<>();

        for (RoutingRule rule : rules) {

            appliedRules.add(rule.getRuleName());

            if (rule.matches(transaction)) {

                boolean fallback =
                        rule instanceof FallbackRule;

                return new RouteDecision(
                        rule.selectProvider(),
                        rule.getReason(),
                        appliedRules,
                        fallback
                );
            }
        }

        return new RouteDecision(
                null,
                "No provider available",
                appliedRules,
                true
        );
    }
}
