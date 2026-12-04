package com.PayNestApplication.service;

import com.PayNestApplication.domain.Customer;
import com.PayNestApplication.domain.Order;
import com.PayNestApplication.domain.Product;
import java.math.BigDecimal;

public class OrderService {

    public Order createOrder(int orderId, Customer customer) {
        return new Order(orderId, customer);
    }

    public void addProductToOrder(Order order, Product product, int quantity) {

    if (product == null) {
        throw new IllegalArgumentException("Product cannot be null");
    }

    if (product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
        throw new IllegalArgumentException("Product price cannot be negative");
    }

    if (quantity <= 0) {
        throw new IllegalArgumentException("Quantity must be greater than zero");
    }

    order.addItem(product, quantity);
}
}