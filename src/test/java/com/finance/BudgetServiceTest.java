package com.finance;

import com.finance.model.Wallet;
import com.finance.service.BudgetService;
import com.finance.service.FinanceService;
import com.finance.service.StatsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BudgetServiceTest {

    private Wallet wallet;
    private BudgetService budgetService;
    private FinanceService financeService;

    @BeforeEach
    void setUp() {
        wallet = new Wallet();
        budgetService = new BudgetService();
        financeService = new FinanceService(new StatsService());
    }

    @Test
    void setAndRemoveBudget() {
        budgetService.setBudget(wallet, "Еда", new BigDecimal("1000"));
        assertEquals(1, wallet.getBudgets().size());
        assertTrue(budgetService.removeBudget(wallet, "Еда"));
        assertTrue(wallet.getBudgets().isEmpty());
    }

    @Test
    void warningOnBudgetExceeded() {
        budgetService.setBudget(wallet, "Еда", new BigDecimal("1000"));
        List<String> warns = financeService.addExpense(wallet, "Еда", new BigDecimal("1200"));
        assertFalse(warns.isEmpty());
        assertTrue(warns.get(0).contains("Превышен"));
    }

    @Test
    void warningOn80Percent() {
        budgetService.setBudget(wallet, "Еда", new BigDecimal("1000"));
        List<String> warns = financeService.addExpense(wallet, "Еда", new BigDecimal("850"));
        assertTrue(warns.stream().anyMatch(s -> s.contains("80%")));
    }
}