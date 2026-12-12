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
            System.out.println(label() + " Processing Wallet Payment of R" + rands(amount));
            if (amount > balance) {
                System.out.println(label() + " Payment Failed: R" + rands(amount)
                        + " is more than the balance of R" + rands(balance));
                return false;
            }
            balance -= amount;
            System.out.println(label() + " Payment Successful. Remaining balance: R" + rands(balance));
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
