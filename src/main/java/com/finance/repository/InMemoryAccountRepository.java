package com.finance.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.finance.model.Account;

public class InMemoryAccountRepository implements AccountRepository{
    private final Map<String, Account> accounts = new LinkedHashMap<>();

    @Override
    public void save(Account account){
        Objects.requireNonNull(account, "An Account cannot be null");
        accounts.put(account.getId(), account);
    }


    @Override
    public Optional<Account> findById(String id){
        Objects.requireNonNull(id, "The account ID cannot be null");
        return Optional.ofNullable(accounts.get(id));
    }

    @Override
    public List<Account> findAll(){
        return new ArrayList<>(accounts.values());
    }

    @Override
    public boolean existsById(String id){
        Objects.requireNonNull(id, "The account ID cannot be null");
        return accounts.containsKey(id);
    }
} 