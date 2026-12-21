package com.PayNestApplication.routing;

import com.PayNestApplication.config.RoutingConfig;
import com.PayNestApplication.domain.Transaction;
import com.PayNestApplication.risk.RiskEvaluator;
import com.PayNestApplication.risk.RiskLevel;
import com.PayNestApplication.rules.RoutingRule;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The routing engine. For each attempt it:
 * <ol>
 *   <li>evaluates the risk level once, before any routing step;</li>
 *   <li>applies the bank gate: an unsupported bank gets no provider and {@code fallbackUsed=false};</li>
 *   <li>runs the rules in ascending priority order and uses the first match (the conflict policy);</li>
 *   <li>if nothing matches, returns no provider with {@code fallbackUsed=false}.</li>
 * </ol>
 * Each returned decision is logged once through {@link DecisionLogger}.
 * Duplicate priorities are rejected when the engine is built, so there is no hidden tie-break.
 */
public class DefaultRoutingEngine implements RoutingEngine {

    /** The name recorded in {@code appliedRules} when the bank gate runs. */
    static final String BANK_GATE_NAME = "BANK_SUPPORT_GATE";

    /** Appended to the reason of every matched decision to record the conflict policy. */
    static final String FIRST_MATCH_NOTE = " (first matching rule in priority order)";

    private final RoutingConfig config;
    private final RiskEvaluator riskEvaluator;
    private final List<RoutingRule> rules;

    /**
     * @param config        the policy used for the bank gate and rail availability
     * @param riskEvaluator the evaluator that gives each attempt its risk level
     * @param rules         the routing rules; they are sorted by priority when the engine is built
     * @throws IllegalArgumentException if two rules share a priority
     */
    public DefaultRoutingEngine(RoutingConfig config, RiskEvaluator riskEvaluator, List<RoutingRule> rules) {
        this.config = config;
        this.riskEvaluator = riskEvaluator;
        this.rules = sortByPriority(rules);
    }

    /**
     * Routes one attempt. The risk evaluator is called exactly once per attempt, because it records the attempt.
     *
     * @param transaction the attempt to route
     * @return the decision, including the rules checked in order and the risk level
     */
    @Override
    public RouteDecision route(Transaction transaction) {

        RiskLevel risk = riskEvaluator.evaluate(transaction);
        String bank = transaction.getBankIdentifier();

        List<String> appliedRules = new ArrayList<>();
        appliedRules.add(BANK_GATE_NAME);

        if (!config.isSupportedBank(bank)) {
            return finish(transaction, new RouteDecision(
                    null,
                    "Bank " + bank + " is not in the supported bank set; no provider routed",
                    appliedRules,
                    false,
                    risk));
        }

        for (RoutingRule rule : rules) {

            appliedRules.add(rule.getRuleName());

            if (rule.matches(transaction)) {
                return finish(transaction, new RouteDecision(
                        rule.selectProvider(),
                        rule.getReason(transaction) + FIRST_MATCH_NOTE,
                        appliedRules,
                        rule.isFallback(),
                        risk));
            }
        }

        return finish(transaction, new RouteDecision(
                null,
                "Bank " + bank + " is supported but no rail qualified: every rail was unavailable or did not match",
                appliedRules,
                false,
                risk));
    }

    /**
     * Sorts the rules by ascending priority and rejects duplicate priorities.
     *
     * @param rules the rules supplied to the engine
     * @return an unmodifiable list in evaluation order
     * @throws IllegalArgumentException if two rules share a priority
     */
    private static List<RoutingRule> sortByPriority(List<RoutingRule> rules) {

        List<RoutingRule> sorted = rules.stream()
                .sorted(Comparator.comparingInt(RoutingRule::getPriority))
                .toList();

        for (int i = 1; i < sorted.size(); i++) {
            int priority = sorted.get(i).getPriority();
            if (priority == sorted.get(i - 1).getPriority()) {
                throw new IllegalArgumentException("Duplicate routing priority " + priority);
            }
        }

        return sorted;
    }

    /**
     * Logs a completed decision exactly once and returns it.
     *
     * @param transaction   the attempt that was routed
     * @param routeDecision the decision to log and return
     * @return the same decision
     */
    private RouteDecision finish(Transaction transaction, RouteDecision routeDecision) {
        DecisionLogger.log(transaction, routeDecision, config);
        return routeDecision;
    }
}