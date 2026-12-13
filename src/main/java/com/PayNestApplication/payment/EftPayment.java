package com.PayNestApplication.payment;

import java.math.BigDecimal;

public class EftPayment implements PaymentMethod {
    private final String bankReference;

   public EftPayment(String bankReference) {
        this.bankReference = bankReference;
    }

    @Override
    public boolean processPayment(double amount) {

        BigDecimal paymentAmount = BigDecimal.valueOf(amount);

        System.out.println(label() + " Processing EFT payment of R " + paymentAmount);

        if(bankReference == null ||
            bankReference.isBlank()) {
            System.out.println(label() + " Payment Failed: Missing bank reference");

            return false;
        }

        System.out.println(
            label() + " Payment Successful"
        );

        return true;
    }

    @Override
    public String getPaymentType() {
        return "EFT";
    }
}
