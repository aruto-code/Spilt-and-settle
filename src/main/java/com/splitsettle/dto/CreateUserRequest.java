package com.splitsettle.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

// ─── Request DTOs (what the client sends us) ─────────────────────────────────

/**
 * Used when creating a new user via POST /api/users
 */
@Data
public class CreateUserRequest {
    @NotBlank(message = "Name is required")
    public String name;

    @Email(message = "Must be a valid email")
    @NotBlank(message = "Email is required")
    public String email;
}
