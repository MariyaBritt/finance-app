package com.finance.util;

import com.finance.exception.FinanceException;

import java.math.BigDecimal;

public class Validators {

    public static String checkString(String s, String fieldName) {
        if (s == null || s.trim().isEmpty()) {
            throw new FinanceException("Поле '" + fieldName + "' не может быть пустым");
        }
        return s.trim();
    }

    public static String checkLogin(String login) {
        String v = checkString(login, "login");
        if (v.length() < 3) {
            throw new FinanceException("Логин слишком короткий (минимум 3 символа)");
        }
        return v;
    }

    public static String checkPassword(String password) {
        if (password == null || password.length() < 4) {
            throw new FinanceException("Пароль слишком короткий (минимум 4 символа)");
        }
        return password;
    }

    public static BigDecimal checkAmount(BigDecimal amount) {
        if (amount == null) {
            throw new FinanceException("Сумма не указана");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new FinanceException("Сумма должна быть больше нуля");
        }
        return amount;
    }

    // удобно сразу из строки получить BigDecimal с проверкой
    public static BigDecimal parseAmount(String s) {
        try {
            BigDecimal v = new BigDecimal(s.replace(",", "."));
            return checkAmount(v);
        } catch (NumberFormatException e) {
            throw new FinanceException("'" + s + "' не похоже на число");
        }
    }
}