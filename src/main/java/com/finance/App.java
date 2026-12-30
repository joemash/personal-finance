package com.finance;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Scanner;

import com.finance.cli.ConsoleMenu;
import com.finance.repository.AccountRepository;
import com.finance.repository.InMemoryAccountRepository;
import com.finance.repository.InMemoryTransactionRepository;
import com.finance.repository.TransactionRepository;
import com.finance.service.AccountService;
import com.finance.service.TransactionService;
import com.finance.util.IdGenerator;
import com.finance.util.SequentialIdGenerator;

/**
 * Why is App the only class that should mention InMemoryAccountRepository?

Because App is responsible for assembling the application.

The other classes should depend on abstractions:
- AccountService depends on AccountRepository.
- ConsoleMenu depends on AccountService.
- InMemoryAccountRepository implements AccountRepository.
This means you can replace in-memory storage with a database-backed repository without rewriting your menu or service.
 * App
 */
public class App {
    public static void main(String[] args) {

        AccountRepository accountRepository = new  InMemoryAccountRepository();
        TransactionRepository transactionRepository = new InMemoryTransactionRepository();
        IdGenerator accountIdGenerator = new SequentialIdGenerator("ACC");
        IdGenerator transactionIdGenerator =
        new SequentialIdGenerator("TXN");

        AccountService accountService = new AccountService(accountRepository, accountIdGenerator);
        TransactionService transactionService = new TransactionService(accountRepository, transactionRepository, transactionIdGenerator, Clock.systemDefaultZone());

        Scanner scanner = new Scanner(System.in);

        ConsoleMenu menu = new ConsoleMenu(accountService, transactionService, scanner, System.out);

        menu.run();

    }
}
