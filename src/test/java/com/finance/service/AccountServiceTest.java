package com.finance.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.finance.dto.AccountRequest;
import com.finance.enums.AccountStatus;
import com.finance.enums.AccountType;
import com.finance.exception.AccountNotFoundException;
import com.finance.model.Account;
import com.finance.repository.AccountRepository;
import com.finance.repository.InMemoryAccountRepository;
import com.finance.util.IdGenerator;
import com.finance.util.SequentialIdGenerator;

public class AccountServiceTest {
   private AccountService service;
   
   
   @BeforeEach
   void setup(){
        AccountRepository repository = new InMemoryAccountRepository();
        IdGenerator idGenerator = new SequentialIdGenerator("ACC");
        service = new AccountService(repository, idGenerator);
   }


   @Test
   void createAccountAssignsGeneratedIdAndStoresIt() { 
        AccountRequest request = new AccountRequest(
            "Jama", AccountType.BANK, new BigDecimal("100")
        );
        Account account = service.createAccount(request);

        assertEquals("ACC-001", account.getId());

        assertEquals(account, service.getAccount(account.getId()));
   }

   @Test
    void createdAccountsGetSequentialIds() { 
        AccountRequest request = new AccountRequest(
            "Jama", AccountType.BANK, new BigDecimal("100")
        );
        AccountRequest secondRequest = new AccountRequest(
            "Jama", AccountType.BANK, new BigDecimal("100")
        );

        service.createAccount(request);
        service.createAccount(secondRequest);

        assertEquals(List.of("ACC-001", "ACC-002"), service.getAllAccounts().stream().map(Account::getId).toList());
    }

    @Test
    void getAccountWithUnknownIdThrowsAccountNotFound() {
        assertThrows(AccountNotFoundException.class, () -> service.getAccount("unknown"));
    }

    @Test
    void closeAccountMarksItClosed() {
        AccountRequest request = new AccountRequest(
            "Jama", AccountType.BANK, new BigDecimal("100")
        );
        Account account = service.createAccount(request);
        
        service.closeAccount(account.getId());

        assertEquals(AccountStatus.CLOSED, account.getStatus());
        
    }

    @Test
    void closingUnknownAccountThrowsAccountNotFound() { 
       assertThrows(AccountNotFoundException.class, () -> service.closeAccount("unknown"));
     
    }

    @Test
    void createAccountRejectsDuplicateId() {

        IdGenerator idGenerator = () -> "ACC-001";

        AccountRequest firstRequest = new AccountRequest(
            "Jama", AccountType.BANK, new BigDecimal("100")
        );
        AccountRequest secondRequest = new AccountRequest(
            "Jama", AccountType.BANK, new BigDecimal("100")
        ); 

       AccountRepository repository = new InMemoryAccountRepository(); 
    
      service = new AccountService(repository, idGenerator);

      service.createAccount(firstRequest);

      assertThrows(IllegalStateException.class, () -> service.createAccount(secondRequest));

    }

}
