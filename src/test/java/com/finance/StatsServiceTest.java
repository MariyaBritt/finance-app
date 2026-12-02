package com.finance;

import com.finance.model.Transaction;
import com.finance.model.TransactionType;
import com.finance.model.Wallet;
import com.finance.service.StatsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StatsServiceTest {

    private Wallet wallet;
    private StatsService stats;

    @BeforeEach
    void setUp() {
        stats = new StatsService();
        wallet = new Wallet();
        wallet.addTransaction(new Transaction(TransactionType.INCOME, "Зарплата", new BigDecimal("20000")));
        wallet.addTransaction(new Transaction(TransactionType.INCOME, "Зарплата", new BigDecimal("40000")));
        wallet.addTransaction(new Transaction(TransactionType.EXPENSE, "Еда", new BigDecimal("800")));
        wallet.addTransaction(new Transaction(TransactionType.EXPENSE, "Развлечения", new BigDecimal("3000")));
    }

    @Test
    void totalIncomeCalculatedCorrectly() {
        assertEquals(0, new BigDecimal("60000").compareTo(stats.totalIncome(wallet)));
    }

    @Test
    void totalExpenseCalculatedCorrectly() {
        assertEquals(0, new BigDecimal("3800").compareTo(stats.totalExpense(wallet)));
    }

    @Test
    void categoriesSummed() {
        Map<String, BigDecimal> m = stats.expenseByCategory(wallet);
        assertEquals(0, new BigDecimal("800").compareTo(m.get("Еда")));
        assertEquals(0, new BigDecimal("3000").compareTo(m.get("Развлечения")));
    }

    @Test
    void fewCategoriesAtOnce() {
        Map<String, BigDecimal> m = stats.expensesForCategories(wallet, List.of("Еда", "Развлечения"));
        assertEquals(0, new BigDecimal("800").compareTo(m.get("Еда")));
        assertEquals(0, new BigDecimal("3000").compareTo(m.get("Развлечения")));
    }
}