package com.finance.model;

import java.util.HashMap;
import java.util.Map;

// обёртка над всеми пользователями — чтобы было удобно сериализовать
public class AppData {
    private Map<String, User> users = new HashMap<>();

    public Map<String, User> getUsers() { return users; }
    public void setUsers(Map<String, User> users) { this.users = users; }
}