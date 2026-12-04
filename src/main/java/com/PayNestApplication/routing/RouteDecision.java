package com.PayNestApplication.routing;

import java.util.List;
import com.PayNestApplication.providers.PaymentProvider;

public class RouteDecision {

    private final PaymentProvider provider;
    private final String reason;
    private final List<String> appliedRules;
    private final boolean fallback;

    public RouteDecision(
            PaymentProvider provider,
            String reason,
            List<String> appliedRules,
            boolean fallback) {

        this.provider = provider;
        this.reason = reason;
        this.appliedRules = appliedRules;
        this.fallback = fallback;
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
}