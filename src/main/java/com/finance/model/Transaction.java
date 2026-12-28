package com.finance.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

import com.finance.enums.TransactionType;


public record Transaction (String id, String reference, TransactionType type, BigDecimal amount, LocalDateTime date, String destinationAccountId, String sourceAccountId){

    public Transaction{
        Objects.requireNonNull(id, "ID cannot be null");
        Objects.requireNonNull(type, "Transaction type cannot be null");
        Objects.requireNonNull(amount, "Amount cannot be null");
        Objects.requireNonNull(date, "Date cannot be null");
        
        if(amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Amount should be greater than zero");
        }

        switch (type) {
            case DEPOSIT:
                 requireAccountId(destinationAccountId, "Destination account is required");
                 if(sourceAccountId != null){
                    throw new IllegalArgumentException("Deposit cannot have a source account");
                 }
                break;
            case WITHDRAWAL:
                 requireAccountId(sourceAccountId, "Source account is required");
                 if (destinationAccountId != null) {
                    throw new IllegalArgumentException("Withdrawal cannot have a destination account");
                 }
                 break;
            case TRANSFER:
               requireAccountId(destinationAccountId, "Destination account is required"); 
               requireAccountId(sourceAccountId, "Source account is required");
               if (sourceAccountId.equals(destinationAccountId)) {
                    throw new IllegalArgumentException("Source and destination accounts must be different");
               }
            default:
                break;
        }

    }

    private  static void requireAccountId(String accountId, String message){
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }

    public static Transaction deposit(String id, String reference, BigDecimal amount, LocalDateTime date, String destinationAccountId){
        return new Transaction(id, reference, TransactionType.DEPOSIT, amount, date, destinationAccountId, null);
    }

    public static Transaction withdraw(String id, String reference, BigDecimal amount, LocalDateTime date, String sourceAccountId){
        return new Transaction(id, reference, TransactionType.WITHDRAWAL, amount, date, null, sourceAccountId);
    }

    public static Transaction transfer(String id, String reference, BigDecimal amount, LocalDateTime date, String destinationAccountId, String sourceAccountId){
        return new Transaction(id, reference, TransactionType.TRANSFER, amount, date, destinationAccountId, sourceAccountId);
    }

}   