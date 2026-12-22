Personal Finance Management System — Phase 1
Let's treat this as a real software project rather than a collection of Java exercises.

We'll build it incrementally, using plain Java, Maven and JUnit 5. No Spring, no database, no Lombok and no external application frameworks.

The objective is to understand not just how to write Java code, but how to design an application whose responsibilities are well separated.
1. Project vision
   We're building a command-line application that allows a user to manage money across multiple financial accounts.

For example:
- Equity Bank — bank account.
- M-Pesa — mobile money account.
- Cash Wallet — cash account.
- Savings — savings account.
  The user should eventually be able to create accounts, deposit money, withdraw money, transfer funds, view balances and generate financial reports.

For Phase 1, however, we'll limit ourselves to the foundation.
2. Phase 1 requirements
   Let's establish what the application must do before deciding how to implement it.
   Functional requirements
   ID	Requirement	Description
   FR-01	Create account	Register a financial account.
   FR-02	List accounts	Display all registered accounts.
   FR-03	Find account	Retrieve an account using its unique ID.
   FR-04	View balance	Display the current balance of an account.
   FR-05	Deposit	Add money to an account.
   FR-06	Withdraw	Deduct money from an account.
   FR-07	Transfer	Move money between two accounts.
   FR-08	View transactions	Display transaction history.
   FR-09	Exit	Exit the application gracefully.
   Business rules
   These are important because they determine how we design our classes.
1. Every account must have a unique identifier.
2. Every account must have a name.
3. Every account must have an account type.
4. Every account must have an opening balance.
5. An account cannot have a negative opening balance.
6. A withdrawal cannot exceed the available balance.
7. Deposits and withdrawals must be greater than zero.
8. A transfer cannot happen between the same account.
9. Closed accounts cannot participate in transactions.
10. Every successful financial operation must generate a transaction record.
    Important: We're not implementing all these rules immediately. We're documenting the expected behaviour so that our design doesn't paint us into a corner.
3. Domain modelling
   Before writing code, let's identify the core entities.

I suggest starting with four:
Account

Represents a financial account belonging to the user.

Attributes: id, name, type, balance, status

Transaction

Represents a financial operation involving an account.

Attributes: id, reference, type, amount, date, account

Category

Classifies transactions, particularly expenses.

Examples: FOOD, RENT, TRANSPORT, UTILITIES

Budget

Represents a spending limit for a category over a period.

Attributes: id, category, amount, period


For now, we'll concentrate on Account and Transaction. Category and Budget can come later.
Account model
An account could look like this conceptually:
Account
-------------------------
id: String
name: String
type: AccountType
balance: BigDecimal
status: AccountStatus
-------------------------
deposit(amount)
withdraw(amount)
close()
getBalance()


Transaction model
Transaction
-------------------------
id: String
reference: String
type: TransactionType
amount: BigDecimal
date: LocalDateTime
accountId: String
-------------------------


Notice something important: we're using BigDecimal for money rather than double.

For financial calculations, double can introduce floating-point precision errors. BigDecimal is the appropriate choice.
Enums
We can represent fixed sets of values using enums.

AccountType
public enum AccountType {
BANK,
MOBILE_MONEY,
CASH,
SAVINGS
}


AccountStatus
public enum AccountStatus {
ACTIVE,
CLOSED
}


TransactionType
public enum TransactionType {
DEPOSIT,
WITHDRAWAL,
TRANSFER
}


These enums prevent arbitrary strings such as "mobile", "Mobile Money" and "MOBILE_MONEY" from representing the same account type.
4. Proposed Maven project structure
   I'd use a package structure that resembles what you'll eventually encounter in Spring Boot, without introducing Spring concepts prematurely.
   personal-finance/
   │
   ├── pom.xml
   │
   └── src/
   │
   ├── main/
   │   └── java/
   │       └── com/
   │           └── finance/
   │               │
   │               ├── Main.java
   │               │
   │               ├── cli/
   │               │   └── ConsoleMenu.java
   │               │
   │               ├── model/
   │               │   ├── Account.java
   │               │   └── Transaction.java
   │               │
   │               ├── enums/
   │               │   ├── AccountType.java
   │               │   ├── AccountStatus.java
   │               │   └── TransactionType.java
   │               │
   │               ├── service/
   │               │   ├── AccountService.java
   │               │   └── TransactionService.java
   │               │
   │               ├── repository/
   │               │   ├── AccountRepository.java
   │               │   ├── TransactionRepository.java
   │               │   ├── InMemoryAccountRepository.java
   │               │   └── InMemoryTransactionRepository.java
   │               │
   │               └── exception/
   │                   ├── AccountNotFoundException.java
   │                   └── InsufficientFundsException.java
   │
   └── test/
   └── java/
   └── com/
   └── finance/
   ├── service/
   └── repository/


Why this structure?
Package	What you'll learn
cli	User input, output, loops, switch statements
model	Classes, records, encapsulation and object behaviour
enums	Enumerations
service	Business logic and dependency injection
repository	Interfaces, implementations and generics
exception	Custom exceptions and error handling
test	JUnit and automated testing
One architectural decision worth highlighting: AccountService shouldn't care whether accounts are stored in an ArrayList, HashMap or a database. It should interact with an AccountRepository interface.

We'll implement that distinction ourselves.
5. How the application will work
   Eventually, when you run Main.java, you'll get something like this:
   Personal Finance Manager
   Running

MAIN MENU
1. Create Account
2. View All Accounts
3. View Account Details
4. Deposit Money
5. Withdraw Money
6. Transfer Money
7. View Transactions
8. Exit


USER INPUT
Select an option: 1

Account Name: M-Pesa
Account Type: MOBILE_MONEY
Opening Balance: 5000

Account created successfully!
Account ID: ACC-001


Illustrative interface. We'll build the actual menu incrementally.
The CLI should be responsible for interacting with the user, not implementing financial business rules.

For example:
ConsoleMenu
|
v
AccountService
|
v
AccountRepository
|
v
InMemoryAccountRepository


This separation will become particularly useful when you start writing tests.
6. A few domain design decisions
   Before implementation, there are three things I want us to get right.

1. Money

Use:
BigDecimal balance;


Not:
double balance;


Also, don't allow external classes to modify the balance directly. Account should expose methods such as deposit() and withdraw().

2. Transactions

A transfer involves two accounts. Therefore, our transaction model should eventually accommodate:
sourceAccountId
destinationAccountId


A deposit only needs a destination account, while a withdrawal only needs a source account.

We should avoid forcing every transaction into an unnecessarily restrictive model.

3. Mutable versus immutable objects

My initial recommendation:
Object	Type	Reason
Account	Class	Its balance and status change.
Transaction	Record	A completed transaction should be immutable.
AccountRequest	Record	Carries account creation information.
Enums	Enum	Fixed sets of allowed values.
7. Your first implementation assignment
   Let's not write the entire application yet.

We'll start by establishing the project and implementing the domain foundation.

Milestone 1
Project setup and domain models
Task 1: Create the Maven project
Use your existing Maven setup.

Suggested coordinates:
groupId:    com.finance
artifactId: personal-finance
version:    1.0-SNAPSHOT


Task 2: Configure JUnit 5
Add the JUnit dependency and ensure Maven can execute tests using:
mvn test


Task 3: Create these initial classes
Only create the following for now:
model/
Account.java
Transaction.java

enums/
AccountType.java
AccountStatus.java
TransactionType.java


Don't implement the services, repositories or CLI yet.
Task 4: Your design exercise
Before writing Account.java, think through these questions:
Domain modelling checkpoint
0/4 answered

1. Should Account.balance be public, private or protected?
   public
   private
   protected


2. Should deposit() return void or the updated balance?
   void
   BigDecimal
   Account


3. Should Transaction be a class or a record?
   Class
   Record


4. Should an account ID be generated by Account or AccountService?
   Account
   AccountService


Review my answers