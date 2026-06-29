package com.GoldFin.goldfin.dto.customer;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CustomerResponse(
        Long id,
        String name,
        String mobile,
        String alternateMobile,
        String email,
        String address,
        String aadhaar,
        String pan,
        LocalDate dateOfBirth,
        String photoUrl,
        String idProofUrl,
        String notes,
        boolean active,
        LocalDateTime createdAt
) {
}
