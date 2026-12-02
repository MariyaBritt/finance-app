package com.finance;

import com.finance.exception.FinanceException;
import com.finance.model.AppData;
import com.finance.model.User;
import com.finance.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService auth;

    @BeforeEach
    void setUp() {
        auth = new AuthService(new AppData());
    }

    @Test
    void registerWorks() {
        User u = auth.register("alice", "pass");
        assertEquals("alice", u.getLogin());
    }

    @Test
    void cantRegisterSameLoginTwice() {
        auth.register("alice", "pass");
        assertThrows(FinanceException.class, () -> auth.register("alice", "another"));
    }

    @Test
    void loginWorks() {
        auth.register("alice", "pass");
        User u = auth.login("alice", "pass");
        assertEquals("alice", u.getLogin());
    }

    @Test
    void loginWithWrongPasswordFails() {
        auth.register("alice", "pass");
        assertThrows(FinanceException.class, () -> auth.login("alice", "wrong"));
    }
}