package com.PayNestApplication.domain;

import com.PayNestApplication.payment.PaymentMethod;
import com.PayNestApplication.payment.PaymentProcessor;
import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.List;

public class Order {

    private final int id;
    private final Customer customer;
    private final List<OrderItem> items;

    public Order(int id, Customer customer) {
        this.id = id;
        this.customer = customer;
        this.items = new ArrayList<>();
    }

    public void addItem(Product product, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        OrderItem orderItem = new OrderItem(product, quantity);
        items.add(orderItem);
    }

    public BigDecimal calculateTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : items) {
            total = total.add(item.calculateTotal());
        }
        return total;
    }

    public void printSummary() {

        System.out.println("===============TAX INVOICE===================");

        System.out.println("Customer: " + customer.getFormattedId());
        System.out.println("Customer: " + customer.getName());
        System.out.println("Email: " + customer.getEmail());
        System.out.println("=============================================");
        System.out.println("Order ID: " + getFormattedId());
        System.out.println("Items:");
        for (OrderItem item : items) {
            System.out.println(item.getProduct().getFormattedId() + "- " + item.getProduct().getName() + " x" + item.getQuantity() + " - R" + String.format("%.0f", item.calculateTotal()));
        }
        System.out.println("=============================================");
        System.out.println("Total: R" + String.format("%.0f", calculateTotal()));
        System.out.println("=============================================");

    }

    public int getId() {
        return id;
    }

    public String getFormattedId() {
        return String.format("ORD-%04d", id);
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public boolean checkout(PaymentMethod paymentMethod) {

        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot checkout an empty order");
        }

        BigDecimal grandTotal = calculateTotal();

        boolean paymentSuccessful = new PaymentProcessor().processPayment(paymentMethod, grandTotal);

        if (paymentSuccessful) {
        System.out.println("================================");
        System.out.println("ORDER COMPLETED SUCCESSFULLY!");
        System.out.println("Order ID: " + getFormattedId());
        System.out.println("Payment Method: " + paymentMethod.getPaymentType());
        System.out.println("Grand Total: R" + String.format("%.0f", grandTotal));
        System.out.println("================================");
    } else {
        System.out.println("ORDER NOT COMPLETED - PAYMENT FAILED.");
    }

    return paymentSuccessful;
    }
}
