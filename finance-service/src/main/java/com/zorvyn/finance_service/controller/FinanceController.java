package com.zorvyn.finance_service.controller;

import com.zorvyn.finance_service.dto.RecordRequestDto;
import com.zorvyn.finance_service.entity.FinancialRecord;
import com.zorvyn.finance_service.entity.TransactionType;
import com.zorvyn.finance_service.service.FinanceService;
import com.zorvyn.shared_core.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/records")
@RequiredArgsConstructor
public class FinanceController {

    private final FinanceService financeService;

    @Operation(
            summary = "Create a financial record",
            description = "Allows ADMINs to create a new income or expense record."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Record created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Forbidden: User does not have ADMIN privileges",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "{\n  \"success\": false,\n  \"message\": \"Access Denied\",\n  \"data\": null,\n  \"timestamp\": \"2026-04-02T16:00:00.000Z\"\n}"
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Validation failed",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "{\n  \"success\": false,\n  \"message\": \"Input validation failed\",\n  \"data\": {\n    \"amount\": \"Amount must be positive\"\n  },\n  \"timestamp\": \"2026-04-02T16:00:00.000Z\"\n}"
                            )
                    )
            )
    })
    @PostMapping(produces = "application/json")
    @PreAuthorize("hasRole('ADMIN')") // Strictly restricted to ADMIN based on requirements
    public ResponseEntity<ApiResponse<FinancialRecord>> createRecord(
            @Valid @RequestBody RecordRequestDto request,
            Authentication authentication) {

        UUID userId = (UUID) authentication.getPrincipal();
        FinancialRecord record = financeService.createRecord(userId, request);
        return ResponseEntity.ok(ApiResponse.success(record, "Record created successfully"));
    }



    @Operation(
            summary = "Update a financial record",
            description = "Allows ADMINs to modify an existing record."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Record updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Forbidden: Only ADMINs can update records",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "{\n  \"success\": false,\n  \"message\": \"Access Denied\",\n  \"data\": null,\n  \"timestamp\": \"2026-04-02T16:00:00.000Z\"\n}"
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Validation failed",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "{\n  \"success\": false,\n  \"message\": \"Input validation failed\",\n  \"data\": {\n    \"amount\": \"Amount must be positive\"\n  },\n  \"timestamp\": \"2026-04-02T16:00:00.000Z\"\n}"
                            )
                    )
            )
    })
    @PutMapping(value = "/{id}", produces = "application/json")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FinancialRecord>> updateRecord(
            @PathVariable UUID id,
            @Valid @RequestBody RecordRequestDto request) {

        FinancialRecord updatedRecord = financeService.updateRecord(id, request);
        return ResponseEntity.ok(ApiResponse.success(updatedRecord, "Record updated successfully"));
    }

    @Operation(
            summary = "Retrieve user records",
            description = "Fetches active financial records with pagination support. Accessible by ADMIN and ANALYST. Supports optional filtering by date, type, or category."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paginated records retrieved successfully")
    @GetMapping(produces = "application/json")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')") // Viewers are restricted to dashboard only
    public ResponseEntity<ApiResponse<Page<FinancialRecord>>> getRecords(
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate date,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        // 1. Create the Pageable object from the request parameters
        Pageable pageable = PageRequest.of(page, size);

        // 2. Pass the pageable object down to the service layer
        return ResponseEntity.ok(ApiResponse.success(
                financeService.getFilteredRecords(type, category, date, pageable), "Records retrieved"));
    }

    @Operation(
            summary = "Delete a financial record",
            description = "Performs a soft delete on a specific record. STRICTLY restricted to ADMIN users."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Record soft-deleted securely"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "Forbidden: Only ADMINs can delete records",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "{\n  \"success\": false,\n  \"message\": \"Access Denied\",\n  \"data\": null,\n  \"timestamp\": \"2026-04-02T16:00:00.000Z\"\n}"
                            )
                    )
            )
    })
    @DeleteMapping(value = "/{id}", produces = "application/json")
    @PreAuthorize("hasRole('ADMIN')") // Only Admins can delete
    public ResponseEntity<ApiResponse<Void>> deleteRecord(@PathVariable UUID id) {
        financeService.deleteRecord(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Record deleted securely"));
    }
}