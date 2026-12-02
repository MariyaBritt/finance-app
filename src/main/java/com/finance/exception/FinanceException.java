package com.finance.exception;

// своё исключение, чтобы отделять ошибки приложения от системных
public class FinanceException extends RuntimeException {

    public FinanceException(String message) {
        super(message);
    }
}