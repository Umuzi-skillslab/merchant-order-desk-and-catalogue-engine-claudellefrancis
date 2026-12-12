package com.PayNestApplication.payment;

import java.math.BigDecimal;

public class CardPayment implements PaymentMethod {
    private final BigDecimal limitPerPayment;

    CardPayment(BigDecimal limitPerPayment) {
        this.limitPerPayment = limitPerPayment;
    }

    private String rands(BigDecimal amount) {
        return String.format(java.util.Locale.ROOT, "%.2f", amount);
    }

    @Override
    public boolean processPayment(double amount) {

        BigDecimal paymentAmount = BigDecimal.valueOf(amount);

        System.out.println(label() + " Processing card payment for amount R " + rands(paymentAmount));

        if(paymentAmount.compareTo(limitPerPayment) > 0) {
            System.out.println(label() + " Payment declined: Amount exceeds the limit");

            return false;
        }

        System.out.println(label() + " Payment approved: R " + rands(paymentAmount));
        return true;
    }

    @Override
    public String getPaymentType() {
        return "CARD";
    }
}
