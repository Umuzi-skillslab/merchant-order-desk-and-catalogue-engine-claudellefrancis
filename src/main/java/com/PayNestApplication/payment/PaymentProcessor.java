package com.PayNestApplication.payment;

import java.math.BigDecimal;

public class PaymentProcessor {

    public boolean processPayment(PaymentMethod method, BigDecimal amount) {

            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Rejected: amount must be greater than R0");
                return false;
            }

            boolean success = method.processPayment(amount.doubleValue());

            if (success) {
                System.out.println("Payment successful via " + method.getPaymentType());
                System.out.println("Amount: R" + String.format(java.util.Locale.ROOT, "%.2f", amount));
            } else {
                System.out.println("Payment failed via " + method.getPaymentType());
            }
            return success;
        }
}
