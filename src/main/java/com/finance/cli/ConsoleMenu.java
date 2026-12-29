package com.finance.cli;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Scanner;

import com.finance.dto.AccountRequest;
import com.finance.enums.AccountType;
import com.finance.exception.AccountNotFoundException;
import com.finance.model.Account;
import com.finance.service.AccountService;

/**
 * Why should ConsoleMenu never check for a negative opening balance itself?
Because that is a business rule, not an input-formatting rule.
The menu should collect the value and pass it to AccountService. The service and Account enforce the domain rules.
This means the same validation applies whether an account is created through the console, a REST API or another interface.
 * 
 */
public class ConsoleMenu {
    private final AccountService accountService;
    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleMenu(AccountService accountService, Scanner scanner, PrintStream out){
        this.accountService = Objects.requireNonNull(accountService);
        this.scanner = Objects.requireNonNull(scanner);
        this.out = Objects.requireNonNull(out);
    }

    public void run() {
        boolean running = true;

        try {
            while (running) {
                printMenu();

                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1" -> createAccount();
                        case "2" -> listAccounts();
                        case "3" -> viewAccount();
                        case "4" -> {
                            out.println("Goodbye!");
                            running = false;
                        }
                        default -> out.println("Invalid option. Please choose 1-4.");
                    }
                } catch (AccountNotFoundException | IllegalArgumentException | IllegalStateException e) {
                    out.println("Error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            out.println("\nInput ended. Goodbye!");
        }
    }


    private void printMenu() {
        out.println("\n===== PERSONAL FINANCE MANAGER =====");
        out.println("1. Create account");
        out.println("2. List accounts");
        out.println("3. View account");
        out.println("4. Exit");
        out.print("Choose an option: ");
    }

    private void createAccount() { 
        out.print("Enter account name: ");
        String name = scanner.nextLine().trim();
        AccountType type = readAccountType();

        BigDecimal openingBalance = readAmount("Enter opening balance: ");
        AccountRequest request = new AccountRequest(
            name,
            type,
            openingBalance
        );
        Account account = accountService.createAccount(request);

        out.println("Account created successfully!");
        out.println("Account ID: " + account.getId());

     }

    private void listAccounts() { 
        List<Account> accounts = accountService.getAllAccounts();

        if (accounts.isEmpty()) {
            out.println("No accounts found.");
            return;
        }

        for (Account account : accounts) {
            out.printf(
                    "%s | %s | %s | Balance: %s%n",
                    account.getId(),
                    account.getName(),
                    account.getType(),
                    account.getBalance()
            );
        }
    }

    private void viewAccount() {
        out.print("Enter account ID: ");
        String accountId = scanner.nextLine().trim();

        Account account = accountService.getAccount(accountId);

        out.println("\n===== ACCOUNT DETAILS =====");
        out.println("ID: " + account.getId());
        out.println("Name: " + account.getName());
        out.println("Type: " + account.getType());
        out.println("Balance: " + account.getBalance());
        out.println("Status: " + account.getStatus());
    }

    /**
     * The method should keep asking until the user enters a valid number.
     * Notice that we don't check whether the amount is negative here.
     * Why? Because the console should not duplicate business validation. 
     * AccountService and Account should enforce the opening balance rules.
     * This method only handles whether the input can be converted into a BigDecimal.
     * @param prompt
     * @return
     */
    private BigDecimal readAmount(String prompt) {
        while (true) {
            out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                //NumberFormatException is a subclass of IllegalArgumentException. How does that affect catch blocks?
                // The more specific exception must be caught first if both are handled in the same try block.
                // If you put IllegalArgumentException first, the NumberFormatException catch becomes unreachable.
                out.println("Invalid amount. Please enter a valid number.");
            }
        }
    }

    private AccountType readAccountType() {
        String availableTypes = String.join(
                ", ",
                Arrays.stream(AccountType.values())
                        .map(Enum::name)
                        .toList()
        );

        while (true) {
            out.print("Enter account type (" + availableTypes + "): ");
            String input = scanner.nextLine().trim().toUpperCase(Locale.ROOT);

            try {
                return AccountType.valueOf(input);
            } catch (IllegalArgumentException e) {
                out.println("Invalid account type. Please try again.");
            }
        }
    }

}