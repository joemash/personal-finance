package com.finance.repository;

import com.finance.model.Account;

/*
AccountRepository specialises the generic contract.
This is where account-specific queries go later (findByStatus(AccountStatus), findByName(...)). 
It also means AccountService depends on AccountRepository rather than the generic type Repository<Account, 
String>, which is clearer to read. You'll see the same pattern in Spring Data: 
interface AccountRepository extends JpaRepository<Account, Long> {}. 
That's often an empty interface, just like yours.
*/
public interface AccountRepository extends Repository<Account, String> {

}