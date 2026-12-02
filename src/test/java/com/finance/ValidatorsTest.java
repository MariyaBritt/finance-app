package com.finance;

import com.finance.exception.FinanceException;
import com.finance.util.Validators;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorsTest {

    @Test
    void parsesValidAmount() {
        assertEquals(0, new BigDecimal("100.5").compareTo(Validators.parseAmount("100.5")));
    }

    @Test
    void rejectsTextInsteadOfNumber() {
        assertThrows(FinanceException.class, () -> Validators.parseAmount("abc"));
    }

    @Test
    void rejectsEmptyCategory() {
        assertThrows(FinanceException.class, () -> Validators.checkString("", "категория"));
    }
}