package com.PayNestApplication.payment;

public class WalletPayment implements PaymentMethod {

    private double balance;

    WalletPayment(double openingBalance) {
        this.balance = openingBalance;
    }

    private static String rands(double amount) {
        return String.format("%.2f", amount);
    }

     @Override
        public boolean processPayment(double amount) {
            System.out.println(label() + " Processing wallet payment for R" + rands(amount));
            if (amount > balance) {
                System.out.println(label() + " Declined: R" + rands(amount)
                        + " is more than the balance of R" + rands(balance));
                return false; // balance is left untouched on a decline
            }
            balance -= amount;
            System.out.println(label() + " Paid. Remaining balance: R" + rands(balance));
            return true;
        }

        double getBalance() {
            return balance;
        }

        @Override
        public String getPaymentType() {
            return "WALLET";
        }
}
