# Personal Finance

A small application that allows someone to manage their finances across multiple accounts, for example:

- M-Pesa wallet
- Equity Bank account
- Cash wallet
- Savings account

Users can deposit money, withdraw money, transfer money between accounts, categorise expenses, set budgets and generate reports.

This is substantially more interesting than the book example because the system has different entities, rules, operations and relationships.

## Table of contents

- [Learning goals](#learning-goals)
- [Project setup](#project-setup)
- [1. What the application should do](#1-what-the-application-should-do)
- [2. Recommended project architecture](#2-recommended-project-architecture)
- [3. Concepts exercised in this project](#3-concepts-exercised-in-this-project)
- [4. Practical Java examples](#4-practical-java-examples)
- [5. Build it in phases](#5-build-it-in-phases)
- [6. Approach to learning](#6-approach-to-learning)

## Learning goals

This project forces you to think about:

- Object-oriented design.
- Interfaces, abstract classes and polymorphism.
- Composition and inheritance.
- Generics and reusable components.
- Collections, Streams and Optional.
- Exception handling and validation.
- File handling and data persistence.
- Functional interfaces and lambdas.
- Unit testing and mocking.
- Design patterns.
- Separation of concerns and dependency injection.

A finance application gives you enough complexity to exercise these concepts without needing a web framework.

## Project setup

The project was generated with the Maven quickstart archetype:

```bash
mvn archetype:generate \
  -DgroupId=com.finance \
  -DartifactId=personal-finance \
  -DarchetypeArtifactId=maven-archetype-quickstart \
  -DarchetypeVersion=1.5 \
  -DinteractiveMode=false
```

## 1. What the application should do

The application is divided into six functional areas.

### A. Account management

Users should be able to create and manage different accounts.

Example:

| Account     | Type           | Opening balance |
|-------------|----------------|----------------:|
| Equity Bank | `BANK`         |          50,000 |
| M-Pesa      | `MOBILE_MONEY` |           5,000 |
| Cash Wallet | `CASH`         |           2,000 |
| Savings     | `SAVINGS`      |         100,000 |

Operations:

- Create an account.
- Retrieve all accounts.
- Find an account by ID.
- Update account details.
- Close an account.
- Retrieve account balance.

### B. Transaction management

This is where the interesting business logic starts.

Users should be able to:

- Deposit money.
- Withdraw money.
- Transfer money between accounts.
- View transaction history.
- Search transactions by date.
- Filter transactions by category.
- Reverse a transaction.

Example:

```text
Transaction #001
Type: DEPOSIT
Account: M-Pesa
Amount: KES 5,000
Date: 2026-12-20

Transaction #002
Type: EXPENSE
Account: M-Pesa
Amount: KES 1,500
Category: FOOD
Date: 2026-12-20
```

Business rules:

- You cannot withdraw more than the available balance.
- You cannot transfer money to the same account.
- You cannot transact on a closed account.
- Transaction amounts must be positive.
- Every transaction must have a unique reference.

### C. Expense categorisation

Allow users to categorise their spending:

- `FOOD`
- `TRANSPORT`
- `RENT`
- `UTILITIES`
- `ENTERTAINMENT`
- `SHOPPING`
- `HEALTH`
- `OTHER`

Operations:

- Create categories.
- Assign categories to expenses.
- Retrieve expenses by category.
- Calculate total spending per category.

### D. Budget management

Users should be able to set monthly budgets.

Example budget for December 2026:

| Category        |     Budget |
|-----------------|-----------:|
| `FOOD`          | KES 10,000 |
| `TRANSPORT`     |  KES 5,000 |
| `ENTERTAINMENT` |  KES 3,000 |

The application should calculate:

```text
Food budget:       10,000
Actual spending:    8,500
Remaining:          1,500
Utilisation:          85%
```

You can introduce business rules such as budget warnings when spending exceeds 80%.

### E. Reporting

This is an excellent opportunity to practise Java Streams.

Build reports such as:

- Total deposits.
- Total withdrawals.
- Total expenses.
- Current account balances.
- Monthly expenditure.
- Highest spending category.
- Transaction count per account.
- Transactions within a date range.

For example:

```java
BigDecimal totalExpenses = transactions.stream()
        .filter(transaction ->
                transaction.type() == TransactionType.EXPENSE)
        .map(Transaction::amount)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
```

This exercises `filter()`, `map()`, method references and `reduce()`.

### F. Data persistence

Initially, store information in memory. Then introduce file persistence using Java's standard library.

For example:

```text
data/
├── accounts.csv
├── transactions.csv
├── categories.csv
└── budgets.csv
```

When the application starts, load the information from the files. When changes happen, persist them.

This introduces:

- File reading and writing.
- `Path` and `Files`.
- Buffered readers and writers.
- Exception handling.
- Data conversion.
- Repository abstractions.

Eventually, you can replace the CSV implementation with a database implementation when you reach JDBC and Spring Data JPA.

## 2. Recommended project architecture

> **Pay particular attention here.** Don't put everything into `App.java` or create one enormous service class.

Organise the application into packages based on responsibility:

```text
src/
├── main/
│   └── java/
│       └── com/finance/
│           │
│           ├── App.java
│           │
│           ├── cli/
│           │   └── ConsoleMenu.java
│           │
│           ├── model/
│           │   ├── Account.java
│           │   ├── Transaction.java
│           │   ├── Budget.java
│           │   └── Category.java
│           │
│           ├── enums/
│           │   ├── AccountType.java
│           │   ├── TransactionType.java
│           │   └── TransactionStatus.java
│           │
│           ├── dto/
│           │   ├── AccountRequest.java
│           │   ├── TransactionRequest.java
│           │   └── TransactionResponse.java
│           │
│           ├── service/
│           │   ├── AccountService.java
│           │   ├── TransactionService.java
│           │   ├── BudgetService.java
│           │   └── ReportService.java
│           │
│           ├── repository/
│           │   ├── Repository.java
│           │   ├── AccountRepository.java
│           │   └── TransactionRepository.java
│           │
│           ├── storage/
│           │   ├── CsvAccountRepository.java
│           │   └── CsvTransactionRepository.java
│           │
│           ├── exception/
│           │   ├── AccountNotFoundException.java
│           │   ├── InsufficientFundsException.java
│           │   └── InvalidTransactionException.java
│           │
│           └── util/
│               ├── IdGenerator.java
│               └── DateUtils.java
│
└── test/
    └── java/
        └── com/finance/
            ├── service/
            ├── repository/
            └── model/
```

This is a suggested starting structure. You don't need to create every file immediately.

Notice the separation:

| Layer      | Responsibility                                    |
|------------|---------------------------------------------------|
| CLI        | Handles console input and output.                 |
| Model      | Represents domain objects and their behaviour.    |
| DTO        | Transfers data into and out of the application.   |
| Service    | Implements business logic.                        |
| Repository | Defines how data is accessed.                     |
| Storage    | Implements actual persistence.                    |
| Exception  | Defines application-specific errors.              |
| Util       | Houses reusable utilities.                        |

This architecture will make the transition to Spring Boot much easier.

## 3. Concepts exercised in this project

| Java concept                  | Where you'll use it                        |
|-------------------------------|--------------------------------------------|
| Classes and objects           | `Account`, `Transaction`, `Budget`         |
| Records                       | Requests, responses and report summaries   |
| Enums                         | Account types, transaction types, statuses |
| Encapsulation                 | Protecting account balances                |
| Inheritance                   | Different account types if justified       |
| Abstract classes              | Shared account behaviour                   |
| Interfaces                    | Repository contracts                       |
| Polymorphism                  | Different repository implementations       |
| Generics                      | Reusable repository interfaces             |
| `ArrayList`                   | Transaction history                        |
| `HashMap`                     | Accounts indexed by ID                     |
| `HashSet`                     | Unique transaction references              |
| Streams                       | Financial reports                          |
| `Optional`                    | Finding accounts and transactions          |
| Lambdas                       | Filtering and sorting                      |
| Exception handling            | Invalid transactions and missing accounts  |
| `BigDecimal`                  | Financial calculations                     |
| `LocalDate` / `LocalDateTime` | Transaction dates                          |
| File I/O                      | CSV persistence                            |
| JUnit 5                       | Automated testing                          |
| Dependency injection          | Injecting repositories into services       |

## 4. Practical Java examples

A few examples of how the concepts fit into the application.

### A. Generics and interfaces

Define a reusable repository contract:

```java
public interface Repository<T, ID> {

    void save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    void deleteById(ID id);
}
```

Then specialise it:

```java
public interface AccountRepository
        extends Repository<Account, String> {

    Optional<Account> findByAccountNumber(String accountNumber);
}
```

Now you understand why Java uses `Repository<T, ID>` and how Spring Data JPA builds on this idea.

### B. Polymorphism

You could have different account types:

```java
public abstract class Account {

    protected String accountNumber;
    protected BigDecimal balance;

    public abstract void withdraw(BigDecimal amount);

    public abstract void deposit(BigDecimal amount);
}
```

Then:

```java
public class SavingsAccount extends Account {

    @Override
    public void withdraw(BigDecimal amount) {
        // Savings-specific withdrawal rules
    }

    @Override
    public void deposit(BigDecimal amount) {
        // Deposit behaviour
    }
}
```

You can explore when inheritance makes sense and when composition would be better.

### C. Dependency injection without Spring

Consider this service:

```java
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }
}
```

You inject the dependency yourself:

```java
AccountRepository repository = new CsvAccountRepository();

AccountService accountService = new AccountService(repository);
```

Later, Spring's dependency injection container will automate much of this object creation and wiring.

### D. Exception handling

Create your own business exception:

```java
public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(String message) {
        super(message);
    }
}
```

Then use it:

```java
public void withdraw(BigDecimal amount) {

    if (amount.compareTo(balance) > 0) {
        throw new InsufficientFundsException(
                "Insufficient account balance"
        );
    }

    balance = balance.subtract(amount);
}
```

This teaches you how to distinguish business errors from ordinary programming errors.

## 5. Build it in phases

Don't attempt to build everything simultaneously. The learning is structured into six phases.

### Phase 1: Core Java and OOP (start here)

- `Account` and `Transaction` classes.
- Records and enums.
- Collections and generics.
- Interfaces and abstract classes.
- Account creation and transaction operations.

**Goal:** Build a working in-memory application.

### Phase 2: Business logic

- Deposits, withdrawals and transfers.
- Validation and business exceptions.
- Transaction references.
- Account balances.
- Expense categorisation.

**Goal:** Make the application enforce real business rules.

### Phase 3: Streams and functional programming

- Filtering and sorting transactions.
- Grouping by category.
- Aggregations using `reduce()`.
- `Predicate`, `Function` and `Consumer`.
- `Optional` and method references.

**Goal:** Build useful financial reports.

### Phase 4: Persistence and I/O

- Repository interfaces.
- CSV implementations.
- File reading and writing.
- Loading application state.
- Data validation during import.

**Goal:** Your application should retain data after restarting.

### Phase 5: Testing and design

- JUnit 5.
- Mockito (introduce it after understanding interfaces).
- Unit and integration tests.
- Dependency injection.
- SOLID principles.
- Refactoring and design patterns.

**Goal:** Build an application that is maintainable and testable.

### Phase 6: Database and JDBC

- SQL and relational modelling.
- JDBC.
- Prepared statements.
- Database transactions.
- Mapping database records to Java objects.

**Goal:** Replace CSV persistence with PostgreSQL.

## 6. Approach to learning

Having the entire implementation upfront would defeat the purpose. Instead, approach this as an actual software engineering project.

For every phase:

1. Establish the requirements.
2. Identify the classes and their responsibilities.
3. Discuss the appropriate Java concepts.
4. Implement the functionality.
5. Write tests.
6. Review the design and identify improvements.
7. Move to the next phase.

Design decisions should be challenged along the way, for example:

- Why should `AccountService` update an account balance directly? Should `Account` own that behaviour?
- Should a transfer be one transaction or two?
- What happens if the debit succeeds but the credit fails?

These are the questions that will help you develop beyond simply learning Java syntax.
