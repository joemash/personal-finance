package com.finance.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import com.finance.enums.AccountStatus;
import com.finance.exception.AccountNotFoundException;
import com.finance.model.Account;
import com.finance.model.Transaction;
import com.finance.repository.AccountRepository;
import com.finance.repository.TransactionRepository;
import com.finance.util.IdGenerator;

public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final IdGenerator idGenerator;
    private final Clock clock;

    public TransactionService(AccountRepository accountRepository, TransactionRepository transactionRepository,
            IdGenerator idGenerator, Clock clock) {
        this.accountRepository = Objects.requireNonNull(accountRepository);
        this.transactionRepository = Objects.requireNonNull(transactionRepository);
        this.idGenerator = Objects.requireNonNull(idGenerator);
        this.clock = Objects.requireNonNull(clock);

    }

    public Transaction deposit(String accountId, BigDecimal amount, String reference) {
        Account account = findAccount(accountId);

        Transaction transaction = Transaction.deposit(
            idGenerator.generateId(),
            reference,
            amount,
            LocalDateTime.now(clock),
            account.getId()
        );
        account.deposit(amount);
        accountRepository.save(account);
        this.transactionRepository.save(transaction);
        return transaction;

    }

    public Transaction withdraw(String accountId, BigDecimal amount, String reference) {
        Account account = findAccount(accountId);

        Transaction transaction = Transaction.withdraw(
            idGenerator.generateId(),
            reference,
            amount,
            LocalDateTime.now(clock),
            account.getId()
        );

        account.withdraw(amount);
        accountRepository.save(account);
        this.transactionRepository.save(transaction);
        return transaction;
    }

    public Transaction transfer(String sourceId, String destinationId,
            BigDecimal amount, String reference) {
        // 1. Find both accounts before changing anything.
       Account sourceAccount = findAccount(sourceId);
       Account destinationAccount = findAccount(destinationId);
        
        // 2. Validate both accounts before withdrawing.  Must happen before source.withdraw().
        ensureOpen(destinationAccount);

        // 3. Create one transaction with the correct ID and account IDs.
        Transaction transaction = Transaction.transfer(
            idGenerator.generateId(),
            reference,
            amount,
            LocalDateTime.now(clock),
            destinationId, 
            sourceId
        );
        // 4. Move the money.
        sourceAccount.withdraw(amount);
        destinationAccount.deposit(amount);
        // 5. Persist the updated accounts and transaction.
        this.accountRepository.save(destinationAccount);
        this.accountRepository.save(sourceAccount);
        this.transactionRepository.save(transaction);
        return transaction;
    }

    public List<Transaction> getHistory(String accountId) {
        findAccount(accountId);
        return this.transactionRepository.findByAccountId(accountId);
    }

    private Account findAccount(String accountId) {
        Objects.requireNonNull(accountId, "Account ID is required");
        return this.accountRepository.findById(accountId).orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    private void ensureOpen(Account account) {
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new IllegalStateException(
                    "Account " + account.getId() + " is closed");
        }
    }

}