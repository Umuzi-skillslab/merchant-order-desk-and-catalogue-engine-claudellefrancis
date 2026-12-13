package com.PayNestApplication.domain;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * One routable payment attempt: the amount, the bank, and when it happened.
 * This is the unit routed and risk-scored. The amount is a {@link BigDecimal}.
 */
public class Transaction {

    private final BigDecimal amount;
    private final String bankIdentifier;
    private final Instant timestamp;

    /**
     * @param amount         the monetary amount of the attempt
     * @param bankIdentifier the bank identifier, for example {@code ABSA}
     * @param timestamp      when the attempt happened
     */
    public Transaction(
            BigDecimal amount,
            String bankIdentifier,
            Instant timestamp) {

        this.amount = amount;
        this.bankIdentifier = bankIdentifier;
        this.timestamp = timestamp;
    }

    /** @return the monetary amount */
    public BigDecimal getAmount() {
        return amount;
    }

    /** @return the bank identifier */
    public String getBankIdentifier() {
        return bankIdentifier;
    }

    /** @return when the attempt happened */
    public Instant getTimestamp() {
        return timestamp;
    }
}