package com.finance.exception;

public class InsufficientFundsException extends RuntimeException{
    public InsufficientFundsException(String accountId){
        super("The account with ID %s has insufficient funds".formatted(accountId));
    }
}