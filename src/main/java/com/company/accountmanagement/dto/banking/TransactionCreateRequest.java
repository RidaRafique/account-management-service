package com.company.accountmanagement.dto.banking;

import com.company.accountmanagement.entity.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransactionCreateRequest(
        @NotNull Long clientId,
        @NotNull Long requestedBy,
        @NotNull TransactionType transactionType,
        Long fromAccountId,
        Long toAccountId,
        String toAccountNumber,
        @NotNull BigDecimal amount,
        @NotBlank String currencyCode) {
}