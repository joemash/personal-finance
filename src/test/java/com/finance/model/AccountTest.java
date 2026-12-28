package com.finance.model;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.finance.enums.AccountStatus;
import com.finance.enums.AccountType;
import com.finance.exception.InsufficientFundsException;

import static org.junit.jupiter.api.Assertions.*;

public class AccountTest {

    private Account account;

    @BeforeEach
    void setup(){
        account = new Account("1090", "Mwas", AccountType.MOBILE_MONEY, new BigDecimal("5000"));
    }
   
    private static void assertMoneyEquals(BigDecimal expectedValue, BigDecimal actualValue){
        assertTrue(expectedValue.compareTo(actualValue) == 0, "Expected balance %s but got %s".formatted(expectedValue, actualValue));
    }

    @Test
    void testDepositingAnAmountIncrementsTheBalance() {
        assertMoneyEquals(new BigDecimal("5000"), account.getBalance());

        account.deposit(new BigDecimal("1000"));

        assertMoneyEquals(new BigDecimal("6000"), account.getBalance());
    }

    @Test
    void testWithdrawingAnAmountBalanceIsCorreclyUpdated() {
        account.withdraw(new BigDecimal("2000"));
        assertMoneyEquals(new BigDecimal("3000"), account.getBalance());
    }

    @Test
    void testWithdrawTheFullBalanceThenBalanceIsSetToZero(){
        account.withdraw(new BigDecimal("5000"));
        assertMoneyEquals(new BigDecimal("0"), account.getBalance());
    }

    @Test
    void testDepositInClosedAccountThrowsAndLeavesBalanceUnchanged(){
        account.close();
        assertThrows(IllegalStateException.class, () -> account.deposit(new BigDecimal("8000")));
        assertMoneyEquals(new BigDecimal("5000"), account.getBalance());
    }

    @Test
    void testWithdrawInClosedAccountThrowsAndLeavesBalanceUnchanged(){
        account.close();
        assertThrows(IllegalStateException.class, () -> account.withdraw(new BigDecimal("8000")));
        assertMoneyEquals(new BigDecimal("5000"), account.getBalance());

    }

    @Test
    void testCloseAlreadyClosedAccountThrows(){
        account.close();
        assertThrows(IllegalStateException.class, () -> account.close());
        assertEquals(AccountStatus.CLOSED, account.getStatus());
    }

    @Test
    void testAccountCreationWithZeroOpeningBalance(){
       Account newAccount = new Account("1900", "Mwas", AccountType.MOBILE_MONEY, new BigDecimal(0));
       assertMoneyEquals(BigDecimal.ZERO, newAccount.getBalance());
    }

    @ParameterizedTest
    @MethodSource("invalidTransactionAmounts")
    void testDepositWithInvalidAmountThrows(
            BigDecimal amount,
            Class<? extends RuntimeException> expectedException
    ) {
        assertThrows(
            expectedException,
            () -> account.deposit(amount)
        );
        assertMoneyEquals(new BigDecimal("5000"), account.getBalance());
    }

    @ParameterizedTest
    @MethodSource("invalidTransactionAmounts")
    void testWithdrawalInvalidAmountThrows(BigDecimal amount, Class<? extends RuntimeException> expectedException){
        assertThrows(expectedException, () -> account.withdraw(amount));
        assertMoneyEquals(new BigDecimal("5000"), account.getBalance());
    }

    static Stream<Arguments> invalidTransactionAmounts() {
        return Stream.of(
            Arguments.of(null, NullPointerException.class),
            Arguments.of(BigDecimal.ZERO, IllegalArgumentException.class),
            Arguments.of(new BigDecimal("-100"), IllegalArgumentException.class)
        );
    }


    @Test
    @DisplayName("withdrawing more than the balance throws and exception and balance remains unchanged")
    void testWithdrawingMoreThanBalanceThrows(){
        // Arrange
        BigDecimal initialBalance = new BigDecimal("5000");

        assertMoneyEquals(initialBalance, account.getBalance());

        //Act and Assert
        InsufficientFundsException exception = assertThrows(InsufficientFundsException.class, () -> account.withdraw(new BigDecimal("90000")));

        assertEquals("The account with ID %s has insufficient funds".formatted(account.getId()), exception.getMessage());

        // Assert Balance Remains the same
        assertMoneyEquals(initialBalance, account.getBalance());
    }

    @ParameterizedTest(name = "Invalid account creation: {0}")
    @MethodSource("invalidAccountArguments")
    void testAccountCreationWithInvalidValuesThrows(
            String description,
            String id,
            String name,
            AccountType type,
            BigDecimal balance,
            Class<? extends RuntimeException> expectedException
    ) {
        assertThrows(
            expectedException,
            () -> new Account(id, name, type, balance)
        );
    }

    static Stream<Arguments> invalidAccountArguments() {
        return Stream.of(
            Arguments.of("null id", null, "Mwas", AccountType.MOBILE_MONEY,
                    new BigDecimal("5000"), NullPointerException.class),

            Arguments.of("empty id", "", "Mwas", AccountType.MOBILE_MONEY,
                    new BigDecimal("5000"), IllegalArgumentException.class),

            Arguments.of("null name", "9089", null, AccountType.MOBILE_MONEY,
                    new BigDecimal("5000"), NullPointerException.class),

            Arguments.of("empty name", "9089", "", AccountType.MOBILE_MONEY,
                    new BigDecimal("5000"), IllegalArgumentException.class),

            Arguments.of("null account type", "9089", "Mwas", null,
                    new BigDecimal("5000"), NullPointerException.class),

            Arguments.of("null balance", "9089", "Mwas", AccountType.MOBILE_MONEY,
                    null, NullPointerException.class),

            Arguments.of("negative bank balance", "9089", "Mwas", AccountType.BANK,
                    new BigDecimal("-5000"), IllegalArgumentException.class),
            
            Arguments.of("whitespaced id value", " ", "Kamau", AccountType.CASH, new BigDecimal("6000"), IllegalArgumentException.class),
            Arguments.of("whitespaced name value", "1778", " ", AccountType.CASH, new BigDecimal("6000"), IllegalArgumentException.class)

        );
    }

    @Test
    @DisplayName("Accounts with the same ID are equal")
    void testAccountWithTheSameIDAreEqual(){
       Account account = new Account("10003", "Macharia", AccountType.SAVINGS, new BigDecimal("500"));
       Account account2 = new Account("10003", "Macharia", AccountType.CASH, new BigDecimal("500"));

       assertEquals(account, account2);

    }

    @Test
    @DisplayName("Accounts with same ID but different balances are equal")
    void testAccountWithSameIDButDifferentBalancesAreEqual(){
        Account account = new Account("10003", "Macharia", AccountType.SAVINGS, new BigDecimal("500"));
        Account account2 = new Account("10003", "Macharia", AccountType.CASH, new BigDecimal("34500"));
        assertEquals(account, account2);
    }

    @Test
    @DisplayName("Accounts with different IDs are not equal")
    void testAccountsWithDifferentIdsAreNotEqual() {
        Account account1 = new Account(
                "9089", "Mwas", AccountType.MOBILE_MONEY,
                new BigDecimal("5000")
        );

        Account account2 = new Account(
                "1000", "Mwas", AccountType.MOBILE_MONEY,
                new BigDecimal("5000")
        );

        assertNotEquals(account1, account2);
    }

    @Test
    @DisplayName("Account is not equal to null")
    void testAccountIsNotEqualToNull() {
        assertNotEquals(account, null);
    }

    @Test
    @DisplayName("Accounts with the same ID have the same hash code")
    void testAccountsWithSameIdHaveSameHashCode() {
        Account account1 = new Account(
                "9089", "Mwas", AccountType.MOBILE_MONEY,
                new BigDecimal("5000")
        );

        Account account2 = new Account(
                "9089", "Mwas", AccountType.MOBILE_MONEY,
                new BigDecimal("10000")
        );

        assertEquals(account1.hashCode(), account2.hashCode());
    }

    @Test
    @DisplayName("Account hash code remains unchanged after a deposit")
    void testHashCodeRemainsUnchangedAfterDeposit() {
        // Arrange
        int initialHashCode = account.hashCode();

        // Act
        account.deposit(new BigDecimal("1000"));

        // Assert
        assertEquals(initialHashCode, account.hashCode());
    }

    @Test
    @DisplayName("Account remains in HashSet after a deposit")
    void testAccountRemainsInHashSetAfterDeposit() {
        // Arrange
        Set<Account> accounts = new HashSet<>();
        accounts.add(account);

        // Verify initial state
        assertTrue(accounts.contains(account));

        // Act
        account.deposit(new BigDecimal("1000"));

        // Assert
        assertTrue(accounts.contains(account));
    }
}
