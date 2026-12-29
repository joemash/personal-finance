package com.finance;

import java.util.Scanner;

import com.finance.cli.ConsoleMenu;
import com.finance.repository.AccountRepository;
import com.finance.repository.InMemoryAccountRepository;
import com.finance.service.AccountService;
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

        IdGenerator idGenerator = new SequentialIdGenerator("ACC");

        AccountService accountService = new AccountService(accountRepository, idGenerator);

        Scanner scanner = new Scanner(System.in);

        ConsoleMenu menu = new ConsoleMenu(accountService, scanner, System.out);

        menu.run();

    }
}
