package com.finance.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.finance.model.Transaction;

public class InMemoryTransactionRepository implements TransactionRepository{
    private final Map<String, Transaction> transactions = new LinkedHashMap<>();


    @Override
    public void save(Transaction transaction){
        Objects.requireNonNull(transaction, "A transaction cannot be null");
        transactions.put(transaction.id(), transaction);
    }
    
    @Override
    public Optional<Transaction> findById(String id){
        Objects.requireNonNull(id, "The transaction ID cannot be null");
        return Optional.ofNullable(transactions.get(id));
    }

    @Override
    public List<Transaction> findAll(){
        return new ArrayList<>(transactions.values());   
    }


    @Override
    public boolean existsById(String id){
        Objects.requireNonNull(id, "The transaction ID cannot be null");
        return transactions.containsKey(id);
    }

    @Override
    public List<Transaction> findByAccountId(String accountId){
        Objects.requireNonNull(accountId, "Account ID cannot be null");
        return  transactions.values().stream()
            .filter(transaction -> accountId.equals(transaction.sourceAccountId())
            || accountId.equals(transaction.destinationAccountId())    
            ).toList();   
    }

}