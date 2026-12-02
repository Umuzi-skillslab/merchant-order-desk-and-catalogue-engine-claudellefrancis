package com.PayNestApplication.domain;

public class Product {

    private final int id;
    private final String name;
    private final double price;

    public Product(int id, String name, double price) {

        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }

        this.id = id;
        this.name = name;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

}
