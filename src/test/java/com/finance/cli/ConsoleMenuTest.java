package com.finance.cli;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Scanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.finance.dto.AccountRequest;
import com.finance.enums.AccountType;
import com.finance.repository.AccountRepository;
import com.finance.repository.InMemoryAccountRepository;
import com.finance.repository.InMemoryTransactionRepository;
import com.finance.repository.TransactionRepository;
import com.finance.service.AccountService;
import com.finance.service.TransactionService;
import com.finance.util.IdGenerator;
import com.finance.util.SequentialIdGenerator;

class ConsoleMenuTest {

    private AccountService accountService;
    private TransactionService transactionService;
    private ByteArrayOutputStream captured;
    private PrintStream out;
    private static final String EXIT_INPUT = "8\n";

    @BeforeEach
    void setUp() {
        AccountRepository accountRepository =
                new InMemoryAccountRepository();

        TransactionRepository transactionRepository = new InMemoryTransactionRepository();

        IdGenerator idGenerator =
                new SequentialIdGenerator("ACC");

        IdGenerator transactionIdGenerator =
            new SequentialIdGenerator("TXN");


        accountService = new AccountService(
                accountRepository,
                idGenerator
        );

        Clock clock = Clock.fixed(
                Instant.parse("2026-01-15T10:00:00Z"),
                ZoneOffset.UTC
        );

        transactionService = new TransactionService(accountRepository, transactionRepository, transactionIdGenerator, clock);

        captured = new ByteArrayOutputStream();
        out = new PrintStream(captured);
    }

    private ConsoleMenu createMenu(String input) {
        Scanner scanner = new Scanner(input);

        return new ConsoleMenu(accountService, transactionService, scanner, out);
    }

    private String runMenu(String input) {
        ConsoleMenu menu = createMenu(input);
        menu.run();

        String output = captured.toString();

        assertFalse(
                output.contains("Input ended. Goodbye!"),
                "Menu unexpectedly terminated because input ran out."
        );

        return output;
    }

    @Test
    void createAccountPrintsNewId() {
        ConsoleMenu menu = createMenu(
            "1\nAnn\nBANK\n5000\n4\n"
        );

        menu.run();

        String output = captured.toString();

        assertTrue(output.contains("Account created successfully!"));
        assertTrue(output.contains("ACC-001"));
    }

    @Test
    void invalidAmountDoesNotCrashTheMenu() {
        ConsoleMenu menu = createMenu(
            "1\nAnn\nBANK\nabc\n5000\n4\n"
        );
        assertDoesNotThrow(menu::run);

        String output = captured.toString();

        assertTrue(output.contains("Invalid amount"));
        assertTrue(output.contains("ACC-001"));
    }

    @Test
    void unknownAccountShowsErrorAndContinues() {
        String output = runMenu("3\nACC-999\n" + EXIT_INPUT);
        assertTrue(output.contains("Error:"));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void unknownOptionShowsMessage() {
        String output = runMenu("99\n" + EXIT_INPUT);

        assertTrue(output.contains("Invalid option"));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void negativeOpeningBalanceShowsErrorAndMenuContinues() {
        ConsoleMenu menu = createMenu(
                "1\nAnn\nBANK\n-500\n4\n"
        );
        
        assertDoesNotThrow(menu::run);

        String output = captured.toString();

        assertTrue(output.contains("Error:"));
        assertTrue(output.contains("Goodbye!"));
        assertFalse(output.contains("Account created successfully!"));
    }

    @Test
    void listingAccountsWhenNoneExistShowsMessage() {
        ConsoleMenu menu = createMenu("2\n4\n");

        menu.run();

        String output = captured.toString();

        assertTrue(output.contains("No accounts found."));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void listingAccountsDisplaysExistingAccounts() {
        accountService.createAccount(
                new AccountRequest(
                        "Main Bank",
                        AccountType.BANK,
                        new BigDecimal("5000")
                )
        );

        ConsoleMenu menu = createMenu("2\n4\n");

        menu.run();

        String output = captured.toString();

        assertTrue(output.contains("ACC-001"));
        assertTrue(output.contains("Main Bank"));
        assertTrue(output.contains("BANK"));
        assertTrue(output.contains("5000"));
    }

    @Test
    void withdrawingTooMuchShowsErrorAndContinues() {
        accountService.createAccount(
                new AccountRequest(
                        "Main Bank",
                        AccountType.BANK,
                        new BigDecimal("1000")
                )
        );

        String output = runMenu(
                "5\nACC-001\n1500\n\n" + EXIT_INPUT
        );

        assertTrue(output.contains("Error:"));
        assertTrue(output.contains("Goodbye!"));
        assertFalse(output.contains("Withdrawal successful!"));
        }

    @Test
    void depositShowsNewBalance() {
        accountService.createAccount(
                new AccountRequest(
                        "Main Bank",
                        AccountType.BANK,
                        new BigDecimal("1000")
                )
        );

        ConsoleMenu menu = createMenu(
                "4\nACC-001\n500\nSalary\n" + EXIT_INPUT
        );

        menu.run();

        String output = captured.toString();

        assertTrue(output.contains("Deposit successful!"));
        assertTrue(output.contains("1500"));
    }


    @Test
    void transferAppearsInBothHistories() {
        accountService.createAccount(
                new AccountRequest("Main Bank", AccountType.BANK,
                        new BigDecimal("2000"))
        );

        accountService.createAccount(
                new AccountRequest("Savings", AccountType.SAVINGS,
                        new BigDecimal("500"))
        );

        transactionService.transfer(
                "ACC-001",
                "ACC-002",
                new BigDecimal("300"),
                "Monthly savings"
        );

        ConsoleMenu senderMenu = createMenu(
                "7\nACC-001\n" + EXIT_INPUT
        );

        senderMenu.run();

        String senderOutput = captured.toString();

        assertTrue(senderOutput.contains("Transfer to ACC-002"));

        captured.reset();

        ConsoleMenu receiverMenu = createMenu(
                "7\nACC-002\n" + EXIT_INPUT
        );

        receiverMenu.run();

        String receiverOutput = captured.toString();

        assertTrue(receiverOutput.contains("Transfer from ACC-001"));
    }

    @Test
    void emptyHistoryShowsMessage() {
        accountService.createAccount(
                new AccountRequest(
                        "Main Bank",
                        AccountType.BANK,
                        new BigDecimal("1000")
                )
        );

        ConsoleMenu menu = createMenu(
                "7\nACC-001\n" + EXIT_INPUT
        );

        menu.run();

        assertTrue(captured.toString().contains("No transactions found."));
    }

    @Test
    void endOfInputDuringAccountCreationExitsCleanly() {
        String output = runMenuExpectingEof("1\nAnn\n");

        assertTrue(output.contains("Input ended. Goodbye!"));
     }

    private String runMenuExpectingEof(String input) {
        ConsoleMenu menu = createMenu(input);
        menu.run();

        return captured.toString(); 
    }

}