package com.zorvyn.iam_service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @Schema(description = "User's registered email address", example = "admin@zorvyn.io")
        @NotBlank(message = "Email is required")
        String email,

        @Schema(description = "Account password", example = "securepassword123")
        @NotBlank(message = "Password is required")
        String password
) {}