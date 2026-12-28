package com.finance.dto;

import java.math.BigDecimal;

import com.finance.enums.AccountType;

public record AccountRequest (
    
    String name,
    AccountType type,
    BigDecimal balance
){}
