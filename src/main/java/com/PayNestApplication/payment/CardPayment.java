package com.PayNestApplication.payment;

public class CardPayment implements PaymentMethod {
    private final double limitPerPayment;

    CardPayment(double limitPerPayment) {
        this.limitPerPayment = limitPerPayment;
    }

    private String rands(double amount) {
        return String.format(java.util.Locale.ROOT, "%.2f", amount);
    }

    @Override
    public boolean processPayment(double amount) {
        System.out.println(label() + "Processing card payment for amount R " + rands(amount));

        if(amount > limitPerPayment) {
            System.out.println(label() + "Payment declined: Amount exceeds the limit of R " + rands(amount)
                    + " is above the limit of R " + rands(limitPerPayment));
            return false;
        }

        System.out.println(label() + "Payment approved: R " + rands(amount));
        return true;
    }

    @Override
    public String getPaymentType() {
        return "CARD";
    }
}
