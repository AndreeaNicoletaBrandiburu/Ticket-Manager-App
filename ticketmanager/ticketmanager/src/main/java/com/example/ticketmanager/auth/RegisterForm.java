package com.example.ticketmanager.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterForm(
    @Email(message = "Must be a valid email address") @NotBlank(message = "Email is required") String email,
    @NotBlank(message = "Full name is required") String name,
    @Size(min=8, message = "Password must be at least 8 characters") String password,
    @NotBlank(message = "Password confirmation is required") String confirmPassword
) {}
