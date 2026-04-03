package com.zorvyn.finance_service.dto;

import com.zorvyn.finance_service.entity.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecordRequestDto(

        @Schema(description = "Transaction amount", example = "1500.50")
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be positive")
        BigDecimal amount,

        @Schema(description = "Type of transaction (INCOME or EXPENSE)", example = "INCOME")
        @NotNull(message = "Type is required")
        TransactionType type,

        @Schema(description = "Category of the transaction", example = "Salary")
        @NotBlank(message = "Category is required")
        String category,

        @Schema(description = "Date of the transaction", example = "2026-04-01")
        @NotNull(message = "Date is required")
        LocalDate date,

        @Schema(description = "Optional description", example = "Monthly paycheck")
        String description
) {}