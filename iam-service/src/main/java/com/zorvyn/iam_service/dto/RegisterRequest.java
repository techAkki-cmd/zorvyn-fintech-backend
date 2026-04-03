package com.zorvyn.iam_service.dto;

import com.zorvyn.iam_service.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(
        @Schema(description = "User's email address", example = "admin@zorvyn.io")
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @Schema(description = "Strong password", example = "SecurePass123!")
        @NotBlank(message = "Password is required")
        String password,

        @Schema(description = "System role", example = "ADMIN")
        Role role
) {}