package com.finance.exception;

public class InsufficientFundsException extends FinanceException{
    public InsufficientFundsException(String accountId){
        super("The account with ID %s has insufficient funds".formatted(accountId));
    }
}