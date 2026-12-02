package com.finance.service;

import com.finance.exception.FinanceException;
import com.finance.model.Transaction;
import com.finance.model.TransactionType;
import com.finance.model.Wallet;
import com.finance.util.Format;
import com.finance.util.Validators;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class FinanceService {
    private final StatsService stats;

    public FinanceService(StatsService stats) {
        this.stats = stats;
    }

    public void addIncome(Wallet w, String category, BigDecimal amount) {
        String c = Validators.checkString(category, "категория");
        Validators.checkAmount(amount);
        w.addTransaction(new Transaction(TransactionType.INCOME, c, amount));
    }

    // возвращает список предупреждений, чтобы потом вывести в консоль
    public List<String> addExpense(Wallet w, String category, BigDecimal amount) {
        String c = Validators.checkString(category, "категория");
        Validators.checkAmount(amount);
        w.addTransaction(new Transaction(TransactionType.EXPENSE, c, amount));

        List<String> warnings = new ArrayList<>();

        // проверка бюджета по категории
        BigDecimal budget = w.getBudgets().get(c);
        if (budget != null) {
            BigDecimal spent = stats.expensesForCategory(w, c);
            BigDecimal left = budget.subtract(spent);
            BigDecimal eightyPercent = budget.multiply(new BigDecimal("0.8"));

            if (left.compareTo(BigDecimal.ZERO) < 0) {
                warnings.add("Превышен бюджет по '" + c + "'. Перерасход: " + Format.money(left.abs()));
            } else if (spent.compareTo(eightyPercent) >= 0) {
                warnings.add("Израсходовано более 80% бюджета по '" + c + "'. Осталось: " + Format.money(left));
            }
        }

        // проверка, что расходы не больше доходов
        BigDecimal inc = stats.totalIncome(w);
        BigDecimal exp = stats.totalExpense(w);
        if (exp.compareTo(inc) > 0) {
            warnings.add("Расходы (" + Format.money(exp) + ") больше доходов (" + Format.money(inc) + ")");
        }

        return warnings;
    }
}