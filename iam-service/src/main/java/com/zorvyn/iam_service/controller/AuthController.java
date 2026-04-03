package com.zorvyn.iam_service.controller;

import com.zorvyn.iam_service.dto.LoginRequest;
import com.zorvyn.iam_service.dto.RegisterRequest;
import com.zorvyn.iam_service.service.AuthService;
import com.zorvyn.shared_core.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "User successfully processed"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Validation failed (e.g., invalid email)",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "{\n  \"success\": false,\n  \"message\": \"Input validation failed\",\n  \"data\": {\n    \"email\": \"Invalid email format\"\n  },\n  \"timestamp\": \"2026-04-02T16:00:00.000Z\"\n}"
                            )
                    )
            )
    })
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                authService.register(request.email(), request.password(), request.role()), "User registered successfully"
        ));
    }


    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "User successfully processed"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "Validation failed (e.g., invalid email)",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = "{\n  \"success\": false,\n  \"message\": \"Input validation failed\",\n  \"data\": {\n    \"email\": \"Invalid email format\"\n  },\n  \"timestamp\": \"2026-04-02T16:00:00.000Z\"\n}"
                            )
                    )
            )
    })
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<String>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                authService.login(request.email(), request.password()), "Login successful"
        ));
    }


    @Operation(
            summary = "Update User Status",
            description = "Allows an ADMIN to activate or deactivate a user account."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User status updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden: Only ADMINs can update user status")
    })
    @PutMapping(value = "/{userId}/status", produces = "application/json")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateUserStatus(
            @PathVariable java.util.UUID userId,
            @RequestBody Map<String, Boolean> request) { // Change @RequestParam to @RequestBody

        boolean isActive = request.get("isActive");
        authService.updateStatus(userId, isActive);

        String statusText = isActive ? "Activated" : "Deactivated";
        return ResponseEntity.ok(ApiResponse.success(null, "User account successfully " + statusText));
    }
}