package com.PayNestApplication.routing;

import java.util.List;
import com.PayNestApplication.providers.PaymentProvider;
import com.PayNestApplication.risk.RiskLevel;

/**
 * The outcome of routing one attempt: the chosen rail, why it was chosen, the audit trail
 * of rules checked and the risk level.
 */
public class RouteDecision {

    private final PaymentProvider provider;
    private final String reason;
    private final List<String> appliedRules;
    private final boolean fallback;
    private final RiskLevel riskLevel;

    /**
     * @param provider     the chosen rail, or {@code null} when no provider qualified
     * @param reason       a readable explanation of the outcome
     * @param appliedRules the rule names checked, in the order they were checked
     * @param fallback     {@code true} only when a fallback rail was deliberately used
     * @param riskLevel    the risk level evaluated for this attempt
     */
    public RouteDecision(
            PaymentProvider provider,
            String reason,
            List<String> appliedRules,
            boolean fallback,
            RiskLevel riskLevel) {

        this.provider = provider;
        this.reason = reason;
        this.appliedRules = List.copyOf(appliedRules);
        this.fallback = fallback;
        this.riskLevel = riskLevel;
    }

    /** @return the chosen rail, or {@code null} when none qualified */
    public PaymentProvider getProvider() {
        return provider;
    }

    /** @return the readable reason for the outcome */
    public String getReason() {
        return reason;
    }

    /** @return the rule names checked, in order */
    public List<String> getAppliedRules() {
        return appliedRules;
    }

    /** @return {@code true} only when a fallback rail was used */
    public boolean isFallback() {
        return fallback;
    }

    /** @return the risk level evaluated for this attempt */
    public RiskLevel getRiskLevel() {
        return riskLevel;
    }
}