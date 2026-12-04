package com.PayNestApplication.rules;

public abstract class AbstractRoutingRule
        implements RoutingRule {

    private final int priority;

    protected AbstractRoutingRule(int priority) {
        this.priority = priority;
    }

    @Override
    public int getPriority() {
        return priority;
    }
}