package com.PayNestApplication.providers;

public class ProviderA
        extends BasePaymentProvider {

    public ProviderA() {
        this(true);
    }

    public ProviderA(boolean available) {
        super("Provider A", available);
    }
}