package com.PayNestApplication.payment;

public class EftPayment implements PaymentMethod {
    private final String bankReference;

    EftPayment(String bankReference) {
        this.bankReference = bankReference;
    }

    @Override
    public boolean processPayment(double amount) {
        System.out.println(label() + "Processing EFT payment of R" + amount);
        if(bankReference == null || bankReference.trim().isEmpty()) {
            System.out.println(label() + "Payment declined: Bank reference is required for EFT payments.");
            return false;
        }
        System.out.println(label() + " Bank reference: " + bankReference);
        return true;
    }

    @Override
    public String getPaymentType() {
        return "EFT";
    }
}
