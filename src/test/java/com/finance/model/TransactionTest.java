package com.finance.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.finance.enums.AccountType;
import com.finance.enums.TransactionType;

public class TransactionTest {
   private static final LocalDateTime DATE = LocalDateTime.of(2026, 1, 15, 10, 0);
   private Account destinationAccount;
   private Account sourceAccount;

   @BeforeEach
   void setup(){
      destinationAccount = new Account("2222", "John-Doe", AccountType.BANK, new BigDecimal("1000"));
      sourceAccount = new Account("1111", "Cate-Kapl", AccountType.BANK, new BigDecimal("500"));
   }

    @Test void depositHasOnlyADestination() {
        Transaction transaction = Transaction.deposit("100", "deposit request", new BigDecimal("1900"), DATE, destinationAccount.getId());
        assertEquals(destinationAccount.getId(), transaction.destinationAccountId());
        assertNull(transaction.sourceAccountId());
    }

    @Test void withdrawalHasOnlyASource() { 
        Transaction transaction = Transaction.withdraw("101", "withdrawal request", new BigDecimal("3500"), DATE, sourceAccount.getId());
        assertEquals(sourceAccount.getId(), transaction.sourceAccountId());
        assertNull(transaction.destinationAccountId());
    }


    @Test void transferHasBothAccounts() { 
        Transaction transaction = Transaction.transfer("102", "transfer request", new BigDecimal("100"), DATE, destinationAccount.getId(), sourceAccount.getId());
        assertEquals(sourceAccount.getId(), transaction.sourceAccountId());
        assertEquals(destinationAccount.getId(), transaction.destinationAccountId());
    }
    @Test void transferToSameAccountThrows() { 
       IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> Transaction.transfer("103", "transfer request", new BigDecimal("2000"), DATE, sourceAccount.getId(), sourceAccount.getId()));
       assertEquals("Source and destination accounts must be different", exception.getMessage());
    }

    @Test
    void depositWithASourceThrows() {
        IllegalArgumentException exception =assertThrows(IllegalArgumentException.class, () ->
            new Transaction(
                "TXN-001",
                "Salary",
                TransactionType.DEPOSIT,
                new BigDecimal("5000"),
                DATE,
                destinationAccount.getId(),  // destination
                sourceAccount.getId()   // invalid source
            )
        );
       assertEquals("Deposit cannot have a source account", exception.getMessage());
    }

    @Test
    void zeroAmountThrows() {
        assertThrows(IllegalArgumentException.class, () ->
            new Transaction(
                "TXN-001",
                "Salary",
                TransactionType.DEPOSIT,
                BigDecimal.ZERO,
                DATE,
                destinationAccount.getId(),
                null
            )
        );
    }

    @Test
    void negativeAmountThrows() {
        assertThrows(IllegalArgumentException.class, () ->
            new Transaction(
                "TXN-002",
                "Salary",
                TransactionType.DEPOSIT,
                new BigDecimal("-100"),
                DATE,
                destinationAccount.getId(),
                null
            )
        );
    }

}
