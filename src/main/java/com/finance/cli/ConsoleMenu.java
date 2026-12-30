package com.finance.cli;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Scanner;

import com.finance.dto.AccountRequest;
import com.finance.enums.AccountType;
import com.finance.exception.FinanceException;
import com.finance.model.Account;
import com.finance.model.Transaction;
import com.finance.service.AccountService;
import com.finance.service.TransactionService;

/**
 * Why should ConsoleMenu never check for a negative opening balance itself?
Because that is a business rule, not an input-formatting rule.
The menu should collect the value and pass it to AccountService. The service and Account enforce the domain rules.
This means the same validation applies whether an account is created through the console, a REST API or another interface.
 * 
 */
public class ConsoleMenu {
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final Scanner scanner;
    private final PrintStream out;

    public ConsoleMenu(AccountService accountService, TransactionService transactionService, Scanner scanner, PrintStream out){
        this.accountService = Objects.requireNonNull(accountService);
        this.transactionService = Objects.requireNonNull(transactionService);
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
                        case "4" -> deposit();
                        case "5" -> withdraw();
                        case "6" -> transfer();
                        case "7" -> viewTransactions();
                        case "8" -> {
                            out.println("Goodbye!");
                            running = false;
                        }
                        default -> out.println("Invalid option. Please choose 1-8.");
                    }
                } catch (FinanceException | IllegalArgumentException | IllegalStateException e) {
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
        out.println("4. Deposit");
        out.println("5. Withdraw");
        out.println("6. Transfer");
        out.println("7. View transaction");
        out.println("8. Exit");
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

    private void deposit() {
        out.print("Enter account ID: ");
        String accountId = scanner.nextLine().trim();

        BigDecimal amount = readAmount("Enter amount: ");
        String reference = readOptional("Enter reference (optional): ");

        Transaction transaction = transactionService.deposit(
                accountId,
                amount,
                reference
        );

        Account account = accountService.getAccount(accountId);

        out.println("Deposit successful!");
        out.println("New balance: " + account.getBalance());
    }

    private void withdraw() {
        out.print("Enter account ID: ");
        String accountId = scanner.nextLine().trim();

        BigDecimal amount = readAmount("Enter amount: ");
        String reference = readOptional("Enter reference (optional): ");

        transactionService.withdraw(accountId, amount, reference);

        Account account = accountService.getAccount(accountId);

        out.println("Withdrawal successful!");
        out.println("New balance: " + account.getBalance());
    }
    private void transfer() {
        out.print("Enter source account ID: ");
        String sourceId = scanner.nextLine().trim();

        out.print("Enter destination account ID: ");
        String destinationId = scanner.nextLine().trim();

        BigDecimal amount = readAmount("Enter amount: ");
        String reference = readOptional("Enter reference (optional): ");

        transactionService.transfer(
                sourceId,
                destinationId,
                amount,
                reference
        );

        Account source = accountService.getAccount(sourceId);

        out.println("Transfer successful!");
        out.println("Source account new balance: " + source.getBalance());
    }

    private void viewTransactions() {
        out.print("Enter account ID: ");
        String accountId = scanner.nextLine().trim();

        List<Transaction> transactions =
                transactionService.getHistory(accountId);

        if (transactions.isEmpty()) {
            out.println("No transactions found.");
            return;
        }

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

        out.printf(
            "%-12s %-20s %12s %-20s %-20s%n",
            "Type",
            "Date",
            "Amount",
            "Description",
            "Reference"
        );

        for (Transaction transaction : transactions) {
            String reference = transaction.reference() == null
                    ? ""
                    : transaction.reference();

            out.printf(
                    "%-12s %-20s %12s %-20s %-20s%n",
                    transaction.type(),
                    transaction.date().format(formatter),
                    transaction.amount(),
                    describe(transaction, accountId),
                    reference
            );
        }

    }

    private String describe(Transaction transaction, String accountId) {
        return switch (transaction.type()) {
            case DEPOSIT -> "Deposit";
            case WITHDRAWAL -> "Withdrawal";
            case TRANSFER -> {
                if (accountId.equals(transaction.sourceAccountId())) {
                    yield "Transfer to " + transaction.destinationAccountId();
                }

                yield "Transfer from " + transaction.sourceAccountId();
            }
        };
    }


    private String readOptional(String prompt) {
        out.print(prompt);
        String input = scanner.nextLine().trim();

        return input.isEmpty() ? null : input;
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