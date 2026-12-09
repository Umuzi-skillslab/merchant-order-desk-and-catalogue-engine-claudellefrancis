package com.PayNestApplication.routing;

import com.PayNestApplication.config.RoutingConfig;
import com.PayNestApplication.rules.RoutingRule;
import com.PayNestApplication.domain.Transaction;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DefaultRoutingEngine implements RoutingEngine {

    static final String BANK_GATE_NAME = "BANK_SUPPORT_GATE";

    private final RoutingConfig config;
    private final List<RoutingRule> rules;

    public DefaultRoutingEngine(RoutingConfig config, List<RoutingRule> rules) {

        this.config = config;

        List<RoutingRule> sorted = rules.stream()
        .sorted(Comparator.comparingInt(RoutingRule::getPriority))
        .toList();

        for(int i = 1; i < sorted.size(); i++) {
            int priority = sorted.get(i).getPriority();
            if (priority == sorted.get(i - 1).getPriority()) {
                throw new IllegalArgumentException(
                    "Duplicate routing priority " + priority);
                )
            }
        }

        this.rules = sorted;
    }

    @Override
    public RouteDecision route(Transaction transaction) {

        List<String> appliedRules = new ArrayList<>();
        String bank = transaction.getBankIdentifier();

        appliedRules.add(BANK_GATE_NAME);
        if (!config.isSupportedBank(bank)) {
            return finish(transaction, new RouteDecision(null, "Bank" + bank + " is not in the supported bank set; no provider routed", appliedRules, false));
        }

        for (RoutingRule rule : rules) {

            appliedRules.add(rule.getRuleName());

            if (rule.matches(transaction)) {
                return finish(transaction, new RouteDecision(rule.selectProvider(), rule.getReason(transaction), appliedRules, rule.isFallback()));
            }
        }

        return finish(transaction, new RouteDecision(null, "Bank " + bank + " is supported but no rail qualified: " + " EFT, CARD and PAYFLEX are unavailable or did not match ", appliedRules, false)
        );
    }

    private static RouteDecision finish(Transaction transaction, RouteDecision routeDecision) {
        DecisionLogger.log(transaction, routeDecision);
        return routeDecision;
    }
}
