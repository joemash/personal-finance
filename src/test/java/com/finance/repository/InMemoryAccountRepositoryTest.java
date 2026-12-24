package com.finance.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.finance.enums.AccountType;
import com.finance.model.Account;

/**
 * InMemoryAccountRepositoryTest
 */
public class InMemoryAccountRepositoryTest {
    /*
    Benefit of using an interface vs class for the test field
    Gain: the test can only use what the contract promises, so it can't 
    depend on implementation details. 
    the same tests could check CsvAccountRepository by changing a single line
     in setup(). Tests that check a contract like this are called contract tests.
    Cost: you can't test methods that exist only on the implementation class.
     */
    private AccountRepository repository;    

    @BeforeEach
    void setup(){
        repository = new InMemoryAccountRepository();
    }

    @Test
    void testSavedAccountCanBeFound(){
        Account account = new Account("5700", "Jerome", AccountType.BANK, new BigDecimal("1000"));

        repository.save(account);

        Optional<Account> found = repository.findById(account.getId());

        assertTrue(found.isPresent());

        assertEquals(account, found.get());

    }

    @Test
    void testFindByUnknownIDReturnsEmptyOptional(){
        Account account = new Account("5700", "Peter", AccountType.CASH, new BigDecimal("3000"));
        repository.save(account);

        Optional<Account> found = repository.findById("45678");

        assertTrue(found.isEmpty());
    }

    @Test
    void findAllReturnsAccountsInInsertionOrder(){

        Account account1 = new Account("100", "Milly", AccountType.CASH, new BigDecimal("9000"));
        Account account2 = new Account("101", "Juang", AccountType.BANK, new BigDecimal("7000"));
        Account account3 = new Account("102", "Keren", AccountType.MOBILE_MONEY, new BigDecimal("5000"));

        repository.save(account1);
        repository.save(account2);
        repository.save(account3);

        List<Account> accounts = repository.findAll();

        assertEquals(List.of("100", "101", "102"), accounts.stream().map(Account::getId).toList());
    }

     @Test
    void modifyingFindAllResultDoesNotAffectRepository() {
        Account originalAccount = new Account("102", "Keren", AccountType.MOBILE_MONEY, new BigDecimal("5000"));
        repository.save(originalAccount);

        List<Account> accounts = repository.findAll();

        accounts.clear();

        assertEquals(1, repository.findAll().size());
        assertTrue(repository.findById("102").isPresent());

    }

    @Test
    void savingSameIdTwiceKeepsOneEntryWithLatestVersion() {
        Account original = new Account("100", "Milly", AccountType.CASH, new BigDecimal("9000"));
        Account replacement= new Account("100", "Joan", AccountType.CASH, new BigDecimal("9000"));

        repository.save(original);
        repository.save(replacement);

        assertEquals(1, repository.findAll().size());
        
        Optional<Account> found = repository.findById("100");

        assertEquals(replacement.getName(), found.get().getName());
    }


    @Test
    void savingNullThrows() {
       assertThrows(NullPointerException.class, () -> repository.save(null));
    }

    @Test
    void existsByIdNullThrows() {
       assertThrows(NullPointerException.class, () -> repository.existsById(null));
    }

    @Test
    void findByIdNullThrows() {
       assertThrows(NullPointerException.class, () -> repository.findById(null));
    }

    @Test
    void updatedAccountKeepsOriginalPosition() {
        Account accountA = new Account("100", "Milly", AccountType.CASH, new BigDecimal("9000"));
        Account accountB = new Account("101", "Juang", AccountType.BANK, new BigDecimal("7000"));
        Account accountC = new Account("102", "Keren", AccountType.MOBILE_MONEY, new BigDecimal("5000"));

        repository.save(accountA);
        repository.save(accountB);
        repository.save(accountC);

        Account updatedAccountA = new Account("100", "Milly Updated", AccountType.CASH, new BigDecimal("9000"));
        repository.save(updatedAccountA);

        assertEquals(List.of("100", "101", "102"), repository.findAll().stream().map(Account::getId).toList());
        assertEquals(updatedAccountA.getName(), repository.findAll().get(0).getName());
    }

    @Test
    void  existsByIdReturnsTrueForSavedId(){
        Account accountA = new Account("100", "Milly", AccountType.CASH, new BigDecimal("9000"));
        repository.save(accountA);
        assertTrue(repository.existsById(accountA.getId()));

    }

    @Test
    void  existsByIdReturnsFalseForUnknownId(){
       assertFalse(repository.existsById("unknown"));

    }
}
