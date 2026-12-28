package com.finance.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.finance.enums.AccountType;
import com.finance.enums.TransactionType;
import com.finance.model.Account;
import com.finance.model.Transaction;

public class InMemoryTransactionRepositoryTest {

    private TransactionRepository repository;
    private Account sourceAccount;
    private Account destinationAccount;
    private static final LocalDateTime DATE = LocalDateTime.of(2026, 1, 15, 10, 0);

    @BeforeEach
    void setup() {
        repository = new InMemoryTransactionRepository();
        sourceAccount = new Account("00001", "Hekima", AccountType.CASH, new BigDecimal("20"));
        destinationAccount = new Account("00002", "Mwas", AccountType.BANK, new BigDecimal("10"));

    }

    @Test
    void transferAppearsInBothAccountHistories() {
        Transaction transfer = Transaction.transfer(
                "TXN-004",
                "transfer",
                new BigDecimal("1000"),
                DATE,
                destinationAccount.getId(),
                sourceAccount.getId()
                
        );
        repository.save(transfer);
        assertEquals(List.of(transfer), repository.findByAccountId(sourceAccount.getId()));
        assertEquals(List.of(transfer), repository.findByAccountId(destinationAccount.getId()));
    }

    @Test
    void unrelatedAccountHasEmptyHistory() {
        //By saving a transaction first, 
        // you establish that the repository contains data.
        // You're now testing whether the repository correctly filters out unrelated 
        // transactions, rather than simply checking that an empty repository returns an empty list.

        Transaction transactionSalary = Transaction.deposit(
                 "TXN-002",
                 "Salary",
                 new BigDecimal("10000"),
                 DATE,
                 destinationAccount.getId()
        );
        repository.save(transactionSalary);
        assertTrue(repository.findByAccountId("TXN-009").isEmpty());
    }

    @Test
    void findByAccountIdRejectsNull() {
        assertThrows(NullPointerException.class, () -> repository.findByAccountId(null));
    }
    
}
