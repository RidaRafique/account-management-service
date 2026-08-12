package com.company.accountmanagement.dto.banking;

import jakarta.validation.constraints.NotNull;

public record DirectDeactivationRequest(
        @NotNull Long deactivatedBy,
        String remarks) {
}
