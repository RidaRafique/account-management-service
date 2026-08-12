package com.company.accountmanagement.dto.banking;

import com.company.accountmanagement.entity.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ClientAccountRequest(
        @NotNull Long clientId,
        @NotNull AccountType accountType,
        @NotBlank String currencyCode) {
}
