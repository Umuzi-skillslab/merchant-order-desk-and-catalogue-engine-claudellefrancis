package com.PayNestApplication.app;

import com.PayNestApplication.domain.Customer;
import com.PayNestApplication.domain.Order;
import com.PayNestApplication.domain.Product;
import com.PayNestApplication.payment.PaymentMethod;
import com.PayNestApplication.payment.PayflexPayment;

import java.math.BigDecimal;

/**
 * Entry point for the PayNest application.
 *
 * Demonstrates customer orders, payment processing,
 * transaction routing, and risk evaluation.
 *
 * The application uses sample data to demonstrate
 * its functionality.
 *
 * @author Claudelle Francis
 * @version 1.0
 */

public class PayNestApplication {

    public static void main(String[] args) {

        // Create products
        Product monitor = new Product(
                1,
                "Monitor",
                new BigDecimal("5000")
        );

        Product iPad = new Product(
                2,
                "iPad",
                new BigDecimal("15000")
        );

        Product keyboard = new Product(
                3,
                "Keyboard",
                new BigDecimal("500")
        );

        // Create customer
        Customer customer = new Customer(
                1001,
                "Claudelle Francis",
                "claudellefrancis@umuzi.org"
        );

        // Create order
        Order order = new Order(1, customer);

        // Add products to order
        order.addItem(monitor, 1);
        order.addItem(iPad, 4);
        order.addItem(keyboard, 3);

        // Print invoice
        order.printSummary();

        // Process payment
        PaymentMethod paymentMethod = new PayflexPayment(20000);

        order.checkout(paymentMethod);
    }
}