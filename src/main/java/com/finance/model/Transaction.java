package com.finance.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private TransactionType type;
    private String category;
    private BigDecimal amount;
    private LocalDateTime timestamp;

    public Transaction() {}

    public Transaction(TransactionType type, String category, BigDecimal amount) {
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.timestamp = LocalDateTime.now();
    }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}