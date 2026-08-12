package com.company.accountmanagement.dto.banking;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record ClientRegisterRequest(
        @NotBlank String username,
        @NotBlank String password,
        @Email @NotBlank String email,
        String phoneNumber,
        @NotBlank String fullName,
        LocalDate dateOfBirth,
        String nationalId,
        String addressLine1,
        String addressLine2,
        String city,
        @NotBlank String branchCode) {
}