package com.PayNestApplication.payment;

public class PayflexPayment implements PaymentMethod {

    private final double availableCredit;

    @Override
    public String getPaymentType() {
        return "PAYFLEX";
    }

    public PayflexPayment(double availableCredit) {
        this.availableCredit = availableCredit;
    }

    private static String rands(double amount) {
        return String.format("%.2f", amount);
    }

     @Override
        public boolean processPayment(double amount) {
            System.out.println(label() + " Processing Payflex Payment of R" + rands(amount));
            if (amount > availableCredit) {
                System.out.println(
                    label() + "Payment Failed: Insufficient Credit - Credit Balance " + availableCredit
                );

                return false;
            }

            System.out.println(label() + " Payment Successful ");
            return true;
        }
}
