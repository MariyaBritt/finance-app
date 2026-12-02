package com.finance.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Wallet {
    private List<Transaction> transactions = new ArrayList<>();
    private Map<String, BigDecimal> budgets = new HashMap<>();
    private Set<String> categories = new LinkedHashSet<>();

    public List<Transaction> getTransactions() { return transactions; }
    public void setTransactions(List<Transaction> transactions) { this.transactions = transactions; }

    public Map<String, BigDecimal> getBudgets() { return budgets; }
    public void setBudgets(Map<String, BigDecimal> budgets) { this.budgets = budgets; }

    public Set<String> getCategories() { return categories; }
    public void setCategories(Set<String> categories) { this.categories = categories; }

    public void addTransaction(Transaction t) {
        transactions.add(t);
        categories.add(t.getCategory());
    }

    public void addCategory(String name) {
        categories.add(name);
    }

    // @JsonIgnore — это вычисляемое значение, в файл его сохранять не надо
    @JsonIgnore
    public BigDecimal calculateBalance() {
        BigDecimal result = BigDecimal.ZERO;
        for (Transaction t : transactions) {
            if (t.getType() == TransactionType.INCOME) {
                result = result.add(t.getAmount());
            } else {
                result = result.subtract(t.getAmount());
            }
        }
        return result;
    }
}