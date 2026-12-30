package com.finance.exception;


public class AccountNotFoundException extends FinanceException {
    public AccountNotFoundException(String accountId){
        super("Account with ID %s not found".formatted(accountId));
    }
    

}