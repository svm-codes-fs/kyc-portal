package com.example.kyc_portal.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StatusUpdateRequest {

    @NotBlank(message = "Status is required")
    private String status;      // VERIFIED or REJECTED (or PENDING to reopen)

    private String remarks;     // required when status is REJECTED
}
