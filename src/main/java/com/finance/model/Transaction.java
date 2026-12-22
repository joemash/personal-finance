package com.finance.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.finance.enums.TransactionType;

/**
 * Transaction
 */
public record Transaction(
    String id,
    String reference,
    TransactionType type,
    BigDecimal amount,
    LocalDateTime date, 
    String accountId

){}