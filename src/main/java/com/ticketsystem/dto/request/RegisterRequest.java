package com.ticketsystem.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO = Data Transfer Object.
 * This is what the client sends in the request body — NOT the entity.
 * Keeping DTOs separate from entities means:
 *  1. You control exactly what fields are exposed
 *  2. Validation rules live here, not on the entity
 *  3. API contract is decoupled from DB schema
 */
@Data
public class RegisterRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    // Role defaults to USER if not provided (set in service layer)
    private String role;
}
