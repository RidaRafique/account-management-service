package com.company.accountmanagement.dto.banking;

import com.company.accountmanagement.entity.ApprovalDecision;
import jakarta.validation.constraints.NotNull;

public record ReviewDecisionRequest(
        @NotNull Long reviewedBy,
        @NotNull ApprovalDecision decision,
        String remarks) {
}