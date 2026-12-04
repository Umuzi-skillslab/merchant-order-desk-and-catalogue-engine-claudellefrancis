package com.PayNestApplication.payment;

public interface PaymentMethod {

    public boolean processPayment(double amount);

    String getPaymentType();

    default String label() {
        return "[" + getPaymentType() + "]";
    }
}
