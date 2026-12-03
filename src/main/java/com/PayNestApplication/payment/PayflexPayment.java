package com.PayNestApplication.payment;

public class PayflexPayment implements PaymentMethod {

    private final double availableCredit;

    public PayflexPayment(double availableCredit) {
        this.availableCredit = availableCredit;
    }

    private static String rands(double amount) {
        return String.format("%.2f", amount);
    }

     @Override
        public boolean processPayment(double amount) {
            System.out.println(label() + " Processing Payflex payment for R" + rands(amount));
            if (amount > availableCredit) {
                System.out.println(label() + " Payflex Declined: R" + rands(amount)
                        + " is more than the available credit " + rands(availableCredit));
                return false;
            }

            System.out.println(label() + " Approved ");
            return true;
        }

        @Override
        public String getPaymentType() {
            return "WALLET";
        }
}
