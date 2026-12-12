package com.PayNestApplication.payment;

import java.math.BigDecimal;

public class WalletPayment implements PaymentMethod {

    private BigDecimal balance;

    WalletPayment(BigDecimal openingBalance) {
        this.balance = openingBalance;
    }

    private static String rands(double amount) {
        return String.format("%.2f", amount);
    }

     @Override
        public boolean processPayment(double amount) {
            System.out.println(label() + " Processing Wallet Payment of R" + rands(amount));
            if (BigDecimal.valueOf(amount).compareTo(balance) > 0) {
                System.out.println(label() + " Payment Failed: R" + rands(amount)
                        + " is more than the balance of R" + rands(balance.doubleValue()));
                return false;
            }
            balance = balance.subtract(BigDecimal.valueOf(amount));
            System.out.println(label() + " Payment Successful. Remaining balance: R" + rands(balance.doubleValue()));
            return true;
        }

        double getBalance() {
            return balance.doubleValue();
        }

        @Override
        public String getPaymentType() {
            return "WALLET";
        }
}
