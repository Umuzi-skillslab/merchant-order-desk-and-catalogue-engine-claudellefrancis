package com.PayNestApplication.payment;

import java.math.BigDecimal;

public interface PaymentMethod {

    public boolean processPayment(BigDecimal amount);

    String getPaymentType();

    default String label() {
        return "[" + getPaymentType() + "]";
    }
}
