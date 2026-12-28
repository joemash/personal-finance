package com.finance.service;

import java.util.List;
import java.util.Objects;

import com.finance.dto.AccountRequest;
import com.finance.exception.AccountNotFoundException;
import com.finance.model.Account;
import com.finance.repository.AccountRepository;
import com.finance.util.IdGenerator;

public class AccountService {
    private final AccountRepository accountRepository;
    private final IdGenerator idGenerator;

    public AccountService(AccountRepository accountRepository, IdGenerator idGenerator){
        this.accountRepository = Objects.requireNonNull(accountRepository);
        this.idGenerator = Objects.requireNonNull(idGenerator);
    }
    
    public Account createAccount(AccountRequest request){
        String id = this.idGenerator.generateId();

        if(this.accountRepository.existsById(id)){
            throw new IllegalStateException("Account with ID %s already exists".formatted(id));
        }

        Account account = new Account(id, request.name(), request.type(), request.balance());

        this.accountRepository.save(account);
        
        return account;
    }


    public Account getAccount(String id){
        return this.accountRepository.findById(id).orElseThrow(() -> new AccountNotFoundException(id));
    }

    public  List<Account> getAllAccounts(){
        return this.accountRepository.findAll();
    }

    public void closeAccount(String id){
        Account account = getAccount(id);
        account.close();
        this.accountRepository.save(account);
    }


}