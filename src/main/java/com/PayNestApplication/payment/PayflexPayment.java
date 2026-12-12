package com.PayNestApplication.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PayflexPayment implements PaymentMethod {

    private final BigDecimal availableCredit;

    public PayflexPayment(double availableCredit) {
        this.availableCredit = toMoney(availableCredit);
    }

    @Override
    public String getPaymentType() {
        return "PAYFLEX";
    }

     @Override
        public boolean processPayment(double amount) {

            BigDecimal payment = toMoney(amount);

            System.out.println(label() + " Processing Payflex Payment of R" + payment.toPlainString());

            if (payment.compareTo(availableCredit) > 0) {
                System.out.println(label() + " Payment Failed: Insufficient Credit");

                return false;
            }

            System.out.println(label() + " Payment Successful ");
            return true;
        }

        private static BigDecimal toMoney(double value) {
            return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
        }
}
