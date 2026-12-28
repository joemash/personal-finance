package com.finance.model;

import java.math.BigDecimal;
import java.util.Objects;

import com.finance.enums.AccountStatus;
import com.finance.enums.AccountType;
import com.finance.exception.InsufficientFundsException;


public class Account {
    private final String id;
    private final String name;
    private final AccountType type;
    private BigDecimal balance;
    private AccountStatus status;

    public Account(String id, String name, AccountType type, BigDecimal openingBalance){
        
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.name = Objects.requireNonNull(name, "name cannot be null"); 
        this.type = Objects.requireNonNull(type, "type cannot be null");
        this.status = AccountStatus.ACTIVE;

        requireNonEmpty("Id", this.id);
        requireNonEmpty("Name", this.name);

       Objects.requireNonNull(openingBalance, "Opening balance cannot be null"); 
        if(openingBalance.compareTo(BigDecimal.ZERO) < 0 ){
            throw new IllegalArgumentException("Opening balance cannot be negative");
        }
        this.balance = openingBalance;
    }

    private static void requireNonEmpty(String fieldName, String fieldValue){
         if (fieldValue.isBlank()){
            throw new IllegalArgumentException("%s Value cannot be empty".formatted(fieldName));
        }
    }

    public void deposit(BigDecimal amount){
        //Amount must be greater than zero. and Account must be active.
        Objects.requireNonNull(amount, "deposit amount cannot be null");
        ensureActive();
        ensureGreaterThanZero(amount);
        this.balance = this.balance.add(amount); 
    }

    public void withdraw(BigDecimal amount){
        // Amount must be greater than zero. Amount cannot exceed balance.Account must be active.
        Objects.requireNonNull(amount, "withdrawal amount cannot be null");
        ensureActive();
        ensureGreaterThanZero(amount);
        if(amount.compareTo(balance) > 0){
            throw new InsufficientFundsException(getId());
        }
        this.balance = this.balance.subtract(amount);
    }

    public void close(){
        ensureActive();
        this.status = AccountStatus.CLOSED;
    }

    private void ensureActive(){
        if (this.status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is closed");
        }
    }

    private void ensureGreaterThanZero(BigDecimal amount){
        if(amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof Account other)) {
            return false;
        }

        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public BigDecimal getBalance(){
        return this.balance;
    }

    public AccountStatus getStatus(){
        return this.status;
    }

    public String getId(){
        return this.id;
    }

    public String getName(){
        return  this.name;
    }

    public AccountType getType(){
        return this.type;
    }

    @Override
    public String toString() {
        return "Account [id=" + id + ", name=" + name + ", type=" + type + ", balance=" + balance + ", status=" + status
                + "]";
    }
}