package com.finance.service;

import com.finance.exception.FinanceException;
import com.finance.model.AppData;
import com.finance.model.User;
import com.finance.util.PasswordHasher;
import com.finance.util.Validators;

public class AuthService {
    private final AppData data;

    public AuthService(AppData data) {
        this.data = data;
    }

    public User register(String login, String password) {
        String l = Validators.checkLogin(login);
        String p = Validators.checkPassword(password);

        if (data.getUsers().containsKey(l)) {
            throw new FinanceException("Пользователь с логином '" + l + "' уже есть");
        }

        User user = new User(l, PasswordHasher.hash(p));
        data.getUsers().put(l, user);
        return user;
    }

    public User login(String login, String password) {
        String l = Validators.checkLogin(login);
        User user = data.getUsers().get(l);

        if (user == null) {
            throw new FinanceException("Пользователь '" + l + "' не найден");
        }
        if (!user.getPasswordHash().equals(PasswordHasher.hash(password))) {
            throw new FinanceException("Неверный пароль");
        }
        return user;
    }
}