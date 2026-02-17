package com.ticketsystem.controller;

import com.ticketsystem.dto.response.ApiResponse;
import com.ticketsystem.dto.response.UserResponse;
import com.ticketsystem.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin-only endpoints for user management.
 * The SecurityConfig already restricts /api/admin/** to ADMIN role at the filter level.
 * @PreAuthorize here adds a second layer of defense (defense in depth).
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")   // Class-level: applies to all methods
@Tag(name = "Admin", description = "User management — ADMIN role required")
public class AdminController {

    private final UserService userService;

    @GetMapping("/users")
    @Operation(summary = "List all users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(userService.getAllUsers()));
    }

    @GetMapping("/users/{id}")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUserById(id)));
    }

    @GetMapping("/technicians")
    @Operation(summary = "List all technicians",
               description = "Useful for the assignment dropdown in a frontend — "
                           + "shows only TECHNICIAN role users.")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getTechnicians() {
        return ResponseEntity.ok(ApiResponse.success(userService.getTechnicians()));
    }

    @PutMapping("/users/{id}/toggle")
    @Operation(summary = "Enable or disable a user account",
               description = "Disabled users cannot log in. "
                           + "Their existing JWT tokens also become invalid because "
                           + "UserDetails.isEnabled() is checked on each request.")
    public ResponseEntity<ApiResponse<Void>> toggleUser(@PathVariable Long id) {
        userService.toggleUserEnabled(id);
        return ResponseEntity.ok(ApiResponse.success("User status toggled", null));
    }
}
