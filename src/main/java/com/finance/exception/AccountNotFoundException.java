package com.finance.exception;


public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(String accountId){
        super("Account with ID %s not found".formatted(accountId));
    }
    

}