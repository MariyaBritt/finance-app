package com.finance.service;

import com.finance.exception.FinanceException;
import com.finance.model.AppData;
import com.finance.model.User;
import com.finance.util.Format;
import com.finance.util.Validators;

import java.math.BigDecimal;
import java.util.List;

public class TransferService {

    // отдельная категория, чтобы переводы были видны в статистике
    public static final String TRANSFER_CAT = "Перевод";

    private final AppData data;
    private final FinanceService financeService;

    public TransferService(AppData data, FinanceService financeService) {
        this.data = data;
        this.financeService = financeService;
    }

    public List<String> transfer(User from, String toLogin, BigDecimal amount) {
        Validators.checkAmount(amount);

        if (from.getLogin().equals(toLogin)) {
            throw new FinanceException("Нельзя перевести деньги самому себе");
        }

        User to = data.getUsers().get(toLogin);
        if (to == null) {
            throw new FinanceException("Пользователь '" + toLogin + "' не найден");
        }

        if (from.getWallet().calculateBalance().compareTo(amount) < 0) {
            throw new FinanceException("Недостаточно средств. Баланс: "
                    + Format.money(from.getWallet().calculateBalance()));
        }

        List<String> warnings = financeService.addExpense(from.getWallet(), TRANSFER_CAT, amount);
        financeService.addIncome(to.getWallet(), TRANSFER_CAT, amount);

        return warnings;
    }
}