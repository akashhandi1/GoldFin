package com.GoldFin.goldfin.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "customers", indexes = {
        @Index(name = "idx_customer_mobile", columnList = "mobile"),
        @Index(name = "idx_customer_name", columnList = "name")
})
public class Customer extends BaseEntity {

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 20)
    private String mobile;

    @Column(name = "alternate_mobile", length = 20)
    private String alternateMobile;

    @Column(length = 120)
    private String email;

    @Column(length = 400)
    private String address;

    @Column(length = 20)
    private String aadhaar;

    @Column(length = 20)
    private String pan;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "photo_url", length = 255)
    private String photoUrl;

    @Column(name = "id_proof_url", length = 255)
    private String idProofUrl;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false)
    private boolean active = true;
}
