package com.finance.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.finance.enums.AccountType;
import com.finance.enums.TransactionType;
import com.finance.exception.AccountNotFoundException;
import com.finance.exception.InsufficientFundsException;
import com.finance.model.Account;
import com.finance.model.Transaction;
import com.finance.repository.AccountRepository;
import com.finance.repository.InMemoryAccountRepository;
import com.finance.repository.InMemoryTransactionRepository;
import com.finance.repository.TransactionRepository;
import com.finance.util.IdGenerator;
import com.finance.util.SequentialIdGenerator;







class TransactionServiceTest {
    // ___ 8: setup with in-memory repositories, a "TXN" generator and a fixed clock
    private static final LocalDateTime EXPECTED_DATE =
            LocalDateTime.of(2026, 1, 15, 10, 0);

    private AccountRepository accountRepository;
    private TransactionRepository transactionRepository;
    private TransactionService service;

    private Account source;
    private Account destination;
    

    @BeforeEach
    void setUp() {
        accountRepository = new InMemoryAccountRepository();
        transactionRepository = new InMemoryTransactionRepository();

        IdGenerator idGenerator = new SequentialIdGenerator("TXN");

        Clock clock = Clock.fixed(
                Instant.parse("2026-01-15T10:00:00Z"),
                ZoneOffset.UTC
        );

        service = new TransactionService(
                accountRepository,
                transactionRepository,
                idGenerator,
                clock
        );

        source = new Account(
                "ACC-001", "Joseph", AccountType.BANK,
                new BigDecimal("1000")
        );

        destination = new Account(
                "ACC-002", "Mary", AccountType.BANK,
                new BigDecimal("500")
        );

        accountRepository.save(source);
        accountRepository.save(destination);
    }

    @Test void depositIncreasesBalanceAndRecordsTransaction() { 
        Transaction transaction = service.deposit("ACC-001", new BigDecimal("500"), "Salary");

        assertEquals(new BigDecimal("1500"), source.getBalance());
        assertEquals(1, transactionRepository.findAll().size());
        assertEquals("TXN-001", transaction.id());
        assertEquals(TransactionType.DEPOSIT, transaction.type());
        assertEquals(EXPECTED_DATE, transaction.date());
        assertEquals("ACC-001", transaction.destinationAccountId());


    }

    @Test
    void withdrawDecreasesBalanceAndRecordsTransaction() {
        Transaction transaction = service.withdraw(
                "ACC-001",
                new BigDecimal("300"),
                "Shopping"
        );

        assertEquals(new BigDecimal("700"), source.getBalance());

        assertEquals(1, transactionRepository.findAll().size());
        assertEquals("TXN-001", transaction.id());
        assertEquals(TransactionType.WITHDRAWAL, transaction.type());
        assertEquals(EXPECTED_DATE, transaction.date());
        assertEquals("ACC-001", transaction.sourceAccountId());
    }

    @Test
    void transferMovesMoneyAndRecordsOneTransaction() {
        accountRepository.save(source);
        accountRepository.save(destination);

        Transaction transaction = service.transfer(
                "ACC-001",
                "ACC-002",
                new BigDecimal("300"),
                "Rent"
        );

        assertEquals(new BigDecimal("700"), source.getBalance());
        assertEquals(new BigDecimal("800"), destination.getBalance());

        assertEquals(1, transactionRepository.findAll().size());
        assertEquals("TXN-001", transaction.id());
        assertEquals(TransactionType.TRANSFER, transaction.type());
        assertEquals(EXPECTED_DATE, transaction.date());
        assertEquals("ACC-001", transaction.sourceAccountId());
        assertEquals("ACC-002", transaction.destinationAccountId());
    }

    private Account[] createTransferAccounts() {
        Account source = new Account(
                "ACC-001", "Joseph", AccountType.BANK,
                new BigDecimal("1000")
        );

        Account destination = new Account(
                "ACC-002", "Mary", AccountType.BANK,
                new BigDecimal("500")
        );

        accountRepository.save(source);
        accountRepository.save(destination);

        return new Account[]{source, destination};
    }

    // For each failure: BOTH balances unchanged AND no transaction recorded
    @Test
    void transferWithInsufficientFundsChangesNothing() {
        Account[] accounts = createTransferAccounts();
        Account source = accounts[0];
        Account destination = accounts[1];

        assertThrows(InsufficientFundsException.class, () ->
                service.transfer(
                        "ACC-001", "ACC-002",
                        new BigDecimal("1500"), "Rent"
                )
        );

        assertEquals(new BigDecimal("1000"), source.getBalance());
        assertEquals(new BigDecimal("500"), destination.getBalance());
        assertTrue(transactionRepository.findAll().isEmpty());
    }

    @Test
    void transferToSameAccountChangesNothing() {
        Account[] accounts = createTransferAccounts();
        Account source = accounts[0];
        Account destination = accounts[1];

        assertThrows(IllegalArgumentException.class, () ->
                service.transfer(
                        "ACC-001", "ACC-001",
                        new BigDecimal("300"), "Rent"
                )
        );

        assertEquals(new BigDecimal("1000"), source.getBalance());
        assertEquals(new BigDecimal("500"), destination.getBalance());
        assertTrue(transactionRepository.findAll().isEmpty());
    }

    @Test
    void transferToUnknownAccountChangesNothing() {
        Account[] accounts = createTransferAccounts();
        Account source = accounts[0];
        Account destination = accounts[1];

        assertThrows(AccountNotFoundException.class, () ->
                service.transfer(
                        "ACC-001", "ACC-999",
                        new BigDecimal("300"), "Rent"
                )
        );

        assertEquals(new BigDecimal("1000"), source.getBalance());
        assertEquals(new BigDecimal("500"), destination.getBalance());
        assertTrue(transactionRepository.findAll().isEmpty());
    }

    @Test
    void transferToClosedAccountChangesNothing() {
        destination.close();

        assertThrows(IllegalStateException.class, () ->
                service.transfer(
                        source.getId(),
                        destination.getId(),
                        new BigDecimal("300"),
                        "Rent"
                )
        );

        assertEquals(new BigDecimal("1000"), source.getBalance());
        assertEquals(new BigDecimal("500"), destination.getBalance());
        assertTrue(transactionRepository.findAll().isEmpty());
    }

    @Test
    void getHistoryThrowsExceptionForUnknownAccount() {
        assertThrows(
                AccountNotFoundException.class,
                () -> service.getHistory("ACC-999")
        );
    }

    @Test
    void depositIntoClosedAccountDoesNotChangeBalanceOrRecordTransaction() {
        source.close();

        BigDecimal originalBalance = source.getBalance();

        assertThrows(
                IllegalStateException.class,
                () -> service.deposit(
                        source.getId(),
                        new BigDecimal("500"),
                        "Salary"
                )
        );

        assertEquals(originalBalance, source.getBalance());
        assertTrue(transactionRepository.findAll().isEmpty());
    }


}