package com.PayNestApplication.rules;

    /**
    * Base class for routing rules. It stores the rule's priority so that subclasses
    * only implement the predicate, the selected rail and the text.
    */
public abstract class AbstractRoutingRule
        implements RoutingRule {

    private final int priority;

    /**
     * @param priority the rule's priority; lower numbers run first
     */
    protected AbstractRoutingRule(int priority) {
        this.priority = priority;
    }


    /** @return the priority given to the constructor */
    @Override
    public int getPriority() {
        return priority;
    }
}