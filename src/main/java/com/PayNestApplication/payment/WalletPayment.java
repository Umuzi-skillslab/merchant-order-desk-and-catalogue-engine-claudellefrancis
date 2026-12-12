package com.PayNestApplication.payment;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class WalletPayment implements PaymentMethod {

    private BigDecimal balance;

    private static BigDecimal toMoney(double amount) {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
    }

    WalletPayment(double openingBalance) {
        this.balance = toMoney(openingBalance);
    }

     @Override
        public boolean processPayment(double amount) {

            BigDecimal payment = toMoney(amount);

            System.out.println(label() + " Processing Wallet Payment of R" + payment.toPlainString());

            if (payment.compareTo(balance) > 0) {
                System.out.println(label() + " Payment Failed: R" + payment.toPlainString() + " is more than the balance of R" + balance.toPlainString());
                return false;
            }

            balance = balance.subtract(payment);
            System.out.println(label() + " Payment Successful. Remaining balance: R" + balance.toPlainString());
            return true;
        }

        BigDecimal getBalance() {
            return balance;
        }

        @Override
        public String getPaymentType() {
            return "WALLET";
        }

}
