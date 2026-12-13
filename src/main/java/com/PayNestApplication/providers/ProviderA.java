package com.PayNestApplication.providers;

/**
 * Simulated processor "Provider A". In the default policy it carries the CARD and PAYFLEX rails.
 * Use the {@code available} flag to simulate an outage when demonstrating routing.
 * The differences of ProviderA and ProviderB are not modelled.
 */
public class ProviderA
        extends BasePaymentProvider {

/** Creates an available Provider A. */
public ProviderA() {
        this(true);
    }

    /**
     * @param available {@code false} simulates an outage, so every rail on this processor is unavailable
     */
    public ProviderA(boolean available) {
        super("Provider A", available);
    }
}