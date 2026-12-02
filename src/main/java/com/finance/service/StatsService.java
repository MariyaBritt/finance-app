package com.finance.service;

import com.finance.model.Transaction;
import com.finance.model.TransactionType;
import com.finance.model.Wallet;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class StatsService {

    public BigDecimal totalIncome(Wallet w) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Transaction t : w.getTransactions()) {
            if (t.getType() == TransactionType.INCOME) {
                sum = sum.add(t.getAmount());
            }
        }
        return sum;
    }

    public BigDecimal totalExpense(Wallet w) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Transaction t : w.getTransactions()) {
            if (t.getType() == TransactionType.EXPENSE) {
                sum = sum.add(t.getAmount());
            }
        }
        return sum;
    }

    public Map<String, BigDecimal> incomeByCategory(Wallet w) {
        Map<String, BigDecimal> res = new TreeMap<>();
        for (Transaction t : w.getTransactions()) {
            if (t.getType() == TransactionType.INCOME) {
                res.merge(t.getCategory(), t.getAmount(), BigDecimal::add);
            }
        }
        return res;
    }

    public Map<String, BigDecimal> expenseByCategory(Wallet w) {
        Map<String, BigDecimal> res = new TreeMap<>();
        for (Transaction t : w.getTransactions()) {
            if (t.getType() == TransactionType.EXPENSE) {
                res.merge(t.getCategory(), t.getAmount(), BigDecimal::add);
            }
        }
        return res;
    }

    public BigDecimal expensesForCategory(Wallet w, String category) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Transaction t : w.getTransactions()) {
            if (t.getType() == TransactionType.EXPENSE && t.getCategory().equals(category)) {
                sum = sum.add(t.getAmount());
            }
        }
        return sum;
    }

    // нужно для подсчёта по нескольким категориям сразу
    public Map<String, BigDecimal> expensesForCategories(Wallet w, List<String> categories) {
        Map<String, BigDecimal> res = new LinkedHashMap<>();
        for (String c : categories) {
            res.put(c, expensesForCategory(w, c));
        }
        return res;
    }

    public Map<String, BigDecimal> expenseByPeriod(Wallet w, LocalDate from, LocalDate to) {
        Map<String, BigDecimal> res = new TreeMap<>();
        for (Transaction t : w.getTransactions()) {
            if (t.getType() != TransactionType.EXPENSE) continue;
            LocalDate d = t.getTimestamp().toLocalDate();
            if (!d.isBefore(from) && !d.isAfter(to)) {
                res.merge(t.getCategory(), t.getAmount(), BigDecimal::add);
            }
        }
        return res;
    }

    public Map<String, BigDecimal> incomeByPeriod(Wallet w, LocalDate from, LocalDate to) {
        Map<String, BigDecimal> res = new TreeMap<>();
        for (Transaction t : w.getTransactions()) {
            if (t.getType() != TransactionType.INCOME) continue;
            LocalDate d = t.getTimestamp().toLocalDate();
            if (!d.isBefore(from) && !d.isAfter(to)) {
                res.merge(t.getCategory(), t.getAmount(), BigDecimal::add);
            }
        }
        return res;
    }
}