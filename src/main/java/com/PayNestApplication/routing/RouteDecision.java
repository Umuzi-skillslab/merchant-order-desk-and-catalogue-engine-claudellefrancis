package com.PayNestApplication.routing;

import java.util.List;
import com.PayNestApplication.providers.PaymentProvider;
import com.PayNestApplication.risk.RiskLevel;

public class RouteDecision {

    private final PaymentProvider provider;
    private final String reason;
    private final List<String> appliedRules;
    private final boolean fallback;
    private final RiskLevel riskLevel;

    public RouteDecision(
            PaymentProvider provider,
            String reason,
            List<String> appliedRules,
            boolean fallback,
            RiskLevel riskLevel) {

        this.provider = provider;
        this.reason = reason;
        this.appliedRules = appliedRules;
        this.fallback = fallback;
        this.riskLevel = riskLevel;
    }

    public PaymentProvider getProvider() {
        return provider;
    }

    public String getReason() {
        return reason;
    }

    public List<String> getAppliedRules() {
        return appliedRules;
    }

    public boolean isFallback() {
        return fallback;
    }

    public RiskLevel getRiskLevel() {
        return riskLevel;
    }
}