package com.example.kyc_portal.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
public class KycRecord {

    @Id
    @NotBlank(message = "ID number is required")
    private String idNumber;
    @NotBlank(message = "ID type is required")

    private String idType;
    @NotBlank(message = "ID name is required")
    private String idName;
    @NotBlank(message = "Client type is required")
    private String clientType;

    private String prefix;
    @NotBlank(message = "First name is required")

    private String firstName;
    private String middleName;
    private String lastName;

    private String relationshipType;
    private String relatedPersonPrefix;
    private String relatedPersonFirstName;
    private String relatedPersonMiddleName;
    private String relatedPersonLastName;

    private String gender;
    private LocalDate dateOfBirth;
    @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be exactly 10 digits")

    private String mobileNumber;
    @Email(message = "Email address is not valid")
    private String emailAddress;
    @NotBlank(message = "Address is required")
    private String addressLine1;
    @NotBlank(message = "City is required")
    private String city;

    private String district;
    @NotBlank(message = "State is required")
    private String state;
    @NotBlank(message = "Country is required")
    private String country;
    @NotBlank(message = "Pin code is required")
    private String pinCode;

    private String correspondenceAddressLine1;
    private String correspondenceCity;
    private String correspondenceDistrict;
    private String correspondenceState;
    private String correspondenceCountry;
    private String correspondencePinCode;

    // ---- KYC verification workflow (added) ----
    // PENDING -> VERIFIED / REJECTED
    private String status;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        if (status == null) {
            status = "PENDING";
        }
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
