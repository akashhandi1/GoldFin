package com.GoldFin.goldfin.dto.auth;

import jakarta.validation.constraints.Email;

public record UpdateProfileRequest(
        String fullName,
        @Email String email,
        String phone,
        String avatarUrl) {
}
