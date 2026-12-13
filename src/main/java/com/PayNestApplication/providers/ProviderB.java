package com.PayNestApplication.providers;

/**
 * Simulated processor "Provider B". In the default policy it carries the EFT and PAYFLEX rail.
 * Use the {@code available} flag to simulate an outage when demonstrating routing.
 * The differences of ProviderA and ProviderB are not modelled.
 */
public class ProviderB
        extends BasePaymentProvider {

/** Creates an available Provider B. */
    public ProviderB() {
       this(true);
    }

    /**
     * @param available {@code false} simulates an outage, so every rail on this processor is unavailable
     */
    public ProviderB(boolean available) {
        super("Provider B", available);
    }
}