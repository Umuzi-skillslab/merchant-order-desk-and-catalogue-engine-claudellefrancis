package com.PayNestApplication.domain;

public class Customer {

    private final int id;
    private final String name;
    private final String email;

    public Customer(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getFormattedId() {
        return String.format("CUST-%04d", id);
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
