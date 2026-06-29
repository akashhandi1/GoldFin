package com.GoldFin.goldfin.dto.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record CustomerRequest(
        @NotBlank String name,
        @NotBlank String mobile,
        String alternateMobile,
        @Email String email,
        String address,
        String aadhaar,
        String pan,
        LocalDate dateOfBirth,
        String photoUrl,
        String idProofUrl,
        String notes
) {
}
