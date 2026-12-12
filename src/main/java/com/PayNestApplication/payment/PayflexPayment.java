package com.PayNestApplication.payment;

import java.math.BigDecimal;

public class PayflexPayment implements PaymentMethod {

    private final BigDecimal availableCredit;

    @Override
    public String getPaymentType() {
        return "PAYFLEX";
    }

    public PayflexPayment(double availableCredit) {
        this.availableCredit = BigDecimal.valueOf(availableCredit);
    }

    private static String rands(double amount) {
        return String.format("%.2f", amount);
    }

     @Override
        public boolean processPayment(double amount) {
            System.out.println(label() + " Processing Payflex Payment of R" + rands(amount));
            if (BigDecimal.valueOf(amount).compareTo(availableCredit) > 0) {
                System.out.println(
                    label() + "Payment Failed: Insufficient Credit - Credit Balance " + availableCredit
                );

                return false;
            }

            System.out.println(label() + " Payment Successful ");
            return true;
        }
}
