package com.PayNestApplication.rules;

public final class AmountRoutingRule {
    private AmountRoutingRule() {

    }

    static boolean isValid(double amount) {
        return amount > 0 && !Double.isNaN(amount) && !Double.isInfinite(amount);
    }
}
