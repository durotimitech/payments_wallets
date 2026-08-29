package com.timmy.payments_wallets.daos.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignupRequest(
    @NotBlank(message = "Email is required") @Email(message = "Email must be a valid email address")
        String email,
    @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        String password,
    @NotBlank(message = "FirstName is required") String firstName,
    @NotBlank(message = "LastName is required") String lastName) {}
