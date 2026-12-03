package com.PayNestApplication.payment;

public class PaymentProcessor {

    boolean processPayment(PaymentMethod method, double amount) {

            if (!(amount > 0)) {
                System.out.println("Rejected: amount must be greater than R0");
                return false;
            }

            boolean success = method.processPayment(amount);

            if (success) {
                System.out.println("Payment successful via " + method.getPaymentType());
                System.out.println("Amount: R" + String.format(java.util.Locale.ROOT, "%.2f", amount));
            } else {
                System.out.println("Payment failed via " + method.getPaymentType());
            }
            return success;
        }
}
