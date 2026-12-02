package com.finance.service;

import com.finance.model.Wallet;
import com.finance.util.Validators;

import java.math.BigDecimal;

public class BudgetService {

    public void setBudget(Wallet w, String category, BigDecimal limit) {
        String c = Validators.checkString(category, "категория");
        Validators.checkAmount(limit);
        w.addCategory(c);
        w.getBudgets().put(c, limit);
    }

    public boolean removeBudget(Wallet w, String category) {
        return w.getBudgets().remove(category) != null;
    }
}