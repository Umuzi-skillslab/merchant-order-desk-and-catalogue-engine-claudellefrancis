package com.PayNestApplication.domain;

import java.math.BigDecimal;
import java.time.Instant;

public class Transaction {

    private final BigDecimal amount;
    private final String bankIdentifier;
    private final Instant timestamp;

    public Transaction(
            BigDecimal amount,
            String bankIdentifier,
            Instant timestamp) {

        this.amount = amount;
        this.bankIdentifier = bankIdentifier;
        this.timestamp = timestamp;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getBankIdentifier() {
        return bankIdentifier;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}