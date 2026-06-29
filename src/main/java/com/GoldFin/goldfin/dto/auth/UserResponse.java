package com.GoldFin.goldfin.dto.auth;

import com.GoldFin.goldfin.enums.Role;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String fullName,
        String email,
        String phone,
        Role role,
        boolean enabled,
        String avatarUrl,
        LocalDateTime lastLogin) {
}
