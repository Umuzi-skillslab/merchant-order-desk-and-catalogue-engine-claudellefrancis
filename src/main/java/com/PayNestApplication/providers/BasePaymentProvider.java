package com.PayNestApplication.providers;

public abstract class BasePaymentProvider {

    private final String name;
    private final boolean available;

    protected BasePaymentProvider(
            String name,
            boolean available) {

        this.name = name;
        this.available = available;
    }

    public String getName() {
        return name;
    }

    public boolean isAvailable() {
        return available;
    }
}