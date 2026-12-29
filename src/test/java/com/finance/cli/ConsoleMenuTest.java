package com.finance.cli;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.Scanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.finance.dto.AccountRequest;
import com.finance.enums.AccountType;
import com.finance.repository.AccountRepository;
import com.finance.repository.InMemoryAccountRepository;
import com.finance.service.AccountService;
import com.finance.util.IdGenerator;
import com.finance.util.SequentialIdGenerator;

class ConsoleMenuTest {

    private AccountService accountService;
    private ByteArrayOutputStream captured;
    private PrintStream out;

    @BeforeEach
    void setUp() {
        AccountRepository accountRepository =
                new InMemoryAccountRepository();

        IdGenerator idGenerator =
                new SequentialIdGenerator("ACC");

        accountService = new AccountService(
                accountRepository,
                idGenerator
        );

        captured = new ByteArrayOutputStream();
        out = new PrintStream(captured);
    }

    private ConsoleMenu createMenu(String input) {
        Scanner scanner = new Scanner(input);

        return new ConsoleMenu(accountService, scanner, out);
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
        ConsoleMenu menu = createMenu(
                "3\nACC-999\n4\n"
        );

        assertDoesNotThrow(menu::run);

        String output = captured.toString();

        assertTrue(output.contains("Error:"));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void unknownOptionShowsMessage() {
        ConsoleMenu menu = createMenu(
                "99\n4\n"
        );

        menu.run();

        String output = captured.toString();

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


}