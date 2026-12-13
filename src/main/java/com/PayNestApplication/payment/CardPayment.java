package com.PayNestApplication.payment;

import java.math.BigDecimal;
/**
 * Represents a card payment method in the PayNest Application.
 *
 * Handles card payments and validates payment amounts against the configured payment limit.
 *
 * @author Claudelle Francis
 * @version 1.0
 */
public class CardPayment implements PaymentMethod {
    private final BigDecimal limitPerPayment;

    public CardPayment(BigDecimal limitPerPayment) {
        this.limitPerPayment = limitPerPayment;
    }

    private String rands(BigDecimal amount) {
        return String.format(java.util.Locale.ROOT, "%.2f", amount);
    }

    @Override
    public boolean processPayment(double amount) {

        BigDecimal paymentAmount = BigDecimal.valueOf(amount);

        System.out.println(label() + " Processing Card Payment of R " + rands(paymentAmount));

        if(paymentAmount.compareTo(limitPerPayment) > 0) {
            System.out.println(label() + " Payment Failed: Amount exceeds the limit");

            return false;
        }

        System.out.println(label() + " Payment Successful: R " + rands(paymentAmount));
        return true;
    }

    @Override
    public String getPaymentType() {
        return "CARD";
    }
}
