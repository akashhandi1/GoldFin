package com.GoldFin.goldfin.dto.auth;

import com.GoldFin.goldfin.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 60) String username,
        @NotBlank @Size(min = 6, max = 100) String password,
        String fullName,
        @Email String email,
        String phone,
        Role role) {
}
