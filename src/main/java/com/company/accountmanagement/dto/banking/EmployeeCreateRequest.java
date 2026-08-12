package com.company.accountmanagement.dto.banking;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmployeeCreateRequest(
        @NotBlank String username,
        @NotBlank String password,
        @Email @NotBlank String email,
        String phoneNumber,
        @NotBlank String fullName,
        String department,
        String jobTitle,
        Long managerId) {
}