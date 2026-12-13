package com.PayNestApplication.providers;

/**
 * A simulated upstream processor. Its only state is a name and an availability flag, which
 * routing uses to decide whether the rails it carries can be selected.
 */
public abstract class BasePaymentProvider {

    private final String name;
    private final boolean available;

    /**
     * @param name      the processor's display name
     * @param available {@code true} when the processor is up
     */
    protected BasePaymentProvider(
            String name,
            boolean available) {

        this.name = name;
        this.available = available;
    }

    /** @return the processor's display name */
    public String getName() {
        return name;
    }

    /** @return {@code true} when the processor is up */
    public boolean isAvailable() {
        return available;
    }
}