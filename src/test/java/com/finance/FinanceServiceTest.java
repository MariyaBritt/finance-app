package com.finance;

import com.finance.exception.FinanceException;
import com.finance.model.Wallet;
import com.finance.service.FinanceService;
import com.finance.service.StatsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FinanceServiceTest {

    private FinanceService service;
    private Wallet wallet;

    @BeforeEach
    void setUp() {
        service = new FinanceService(new StatsService());
        wallet = new Wallet();
    }

    @Test
    void addIncomeChangesBalance() {
        service.addIncome(wallet, "Зарплата", new BigDecimal("1000"));
        assertEquals(0, new BigDecimal("1000").compareTo(wallet.calculateBalance()));
    }

    @Test
    void addExpenseDecreasesBalance() {
        service.addIncome(wallet, "Зарплата", new BigDecimal("1000"));
        service.addExpense(wallet, "Еда", new BigDecimal("300"));
        assertEquals(0, new BigDecimal("700").compareTo(wallet.calculateBalance()));
    }

    @Test
    void negativeAmountNotAllowed() {
        assertThrows(FinanceException.class,
                () -> service.addIncome(wallet, "Зарплата", new BigDecimal("-10")));
    }

    @Test
    void emptyCategoryNotAllowed() {
        assertThrows(FinanceException.class,
                () -> service.addExpense(wallet, "  ", new BigDecimal("10")));
    }
}