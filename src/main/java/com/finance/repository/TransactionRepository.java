package com.finance.repository;

import java.util.List;

import com.finance.model.Transaction;

public interface TransactionRepository extends Repository<Transaction, String>{
    
    //  find all transactions for one account

    List<Transaction> findByAccountId(String accountId);
    
} 