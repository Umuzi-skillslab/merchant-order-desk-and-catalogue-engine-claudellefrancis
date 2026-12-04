package com.PayNestApplication.payment;

public class EftPayment implements PaymentMethod {
    private final String bankReference;

    EftPayment(String bankReference) {
        this.bankReference = bankReference;
    }

    @Override
    public boolean processPayment(double amount) {
        System.out.println(label() + "Processing EFT payment");

        if(bankReference == null ||
            bankReference.isBlank()) {
            System.out.println(label() + "[EFT] Failed: Missing bank reference");

            return false;
        }

        System.out.println(
            "[EFT] Payment Successful"
        );

        return true;
    }

    @Override
    public String getPaymentType() {
        return "EFT";
    }
}
