package com.finance;

import com.finance.exception.FinanceException;
import com.finance.model.AppData;
import com.finance.model.User;
import com.finance.service.AuthService;
import com.finance.service.FinanceService;
import com.finance.service.StatsService;
import com.finance.service.TransferService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TransferServiceTest {

    private User alice;
    private User bob;
    private TransferService transfers;

    @BeforeEach
    void setUp() {
        AppData data = new AppData();
        AuthService auth = new AuthService(data);
        alice = auth.register("alice", "1111");
        bob = auth.register("bob", "2222");

        FinanceService fs = new FinanceService(new StatsService());
        fs.addIncome(alice.getWallet(), "Зарплата", new BigDecimal("1000"));

        transfers = new TransferService(data, fs);
    }

    @Test
    void transferMovesMoney() {
        transfers.transfer(alice, "bob", new BigDecimal("300"));
        assertEquals(0, new BigDecimal("700").compareTo(alice.getWallet().calculateBalance()));
        assertEquals(0, new BigDecimal("300").compareTo(bob.getWallet().calculateBalance()));
    }

    @Test
    void insufficientFunds() {
        assertThrows(FinanceException.class,
                () -> transfers.transfer(alice, "bob", new BigDecimal("5000")));
    }

    @Test
    void noTransferToUnknownUser() {
        assertThrows(FinanceException.class,
                () -> transfers.transfer(alice, "ghost", new BigDecimal("10")));
    }
}