package com.PayNestApplication.providers;

public class ProviderB
        extends BasePaymentProvider {

    public ProviderB() {
       this(true);
    }

    public ProviderB(boolean available) {
        super("Provider B", available);
    }
}