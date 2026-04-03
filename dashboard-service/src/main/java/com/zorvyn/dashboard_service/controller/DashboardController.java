package com.zorvyn.dashboard_service.controller;

import com.zorvyn.dashboard_service.dto.DashboardSummary;
import com.zorvyn.dashboard_service.service.DashboardService;
import com.zorvyn.shared_core.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @io.swagger.v3.oas.annotations.Operation(
            summary = "Generate Dashboard Summary",
            description = "Calculates total income, total expenses, net balance, and groups expenses by category. Accessible by all authenticated roles (ADMIN, ANALYST, VIEWER)."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Dashboard summary generated successfully"
    )
    @GetMapping(value = "/summary", produces = "application/json")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST', 'VIEWER')") // Note: Viewers CAN access the dashboard
    public ResponseEntity<ApiResponse<DashboardSummary>> getDashboardSummary(Authentication authentication) {
        DashboardSummary summary = dashboardService.getCompanySummary();
        return ResponseEntity.ok(ApiResponse.success(summary, "Dashboard summary generated successfully"));
    }
}