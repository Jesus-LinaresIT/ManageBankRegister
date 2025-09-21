package com.accountManagement.creative.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record AccountTransactionDTO(
        Long accountId,
        Long transactionId,
        BigDecimal amount,
        BigDecimal newBalance,
        Instant appliedAt
) { }
