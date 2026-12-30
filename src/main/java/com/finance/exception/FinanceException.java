package com.finance.exception;

public abstract class FinanceException extends RuntimeException {
    public FinanceException(String message) {
        super(message);
    }
}