package com.example.kyc_portal.controller;

import com.example.kyc_portal.DTO.DashboardStatsResponse;
import com.example.kyc_portal.DTO.KycSearchRequest;
import com.example.kyc_portal.DTO.StatusUpdateRequest;
import com.example.kyc_portal.model.KycRecord;
import com.example.kyc_portal.service.KycService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "KYC Management APIs", description = "Operations for creating, searching, updating, verifying and deleting KYC records")
@RequestMapping("/api/kyc")
@RestController

public class KycController {

    private final KycService service;

    // Constructor injection (recommended over field @Autowired)
    public KycController(KycService service) {
        this.service = service;
    }

    @Operation(summary = "Get all KYC records")
    @GetMapping("/kyc")
    public List<KycRecord> getAllKyc() {
        return service.getAllKyc();
    }

    @Operation(summary = "Create a new KYC Record")
    @PostMapping("/create")
    public ResponseEntity<KycRecord> createKyc(@Valid @RequestBody KycRecord record) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createKyc(record));
    }

    @Operation(summary = "Search an existing KYC Record")
    @PostMapping("/search")
    public KycRecord searchKyc(@RequestBody KycSearchRequest request)
    {
        return service.searchKyc(request);
    }

    @Operation(summary = "Update an existing KYC Record")
    @PutMapping("/update/{idNumber}")
    public KycRecord updateKyc(
            @PathVariable String idNumber,
            @RequestBody KycRecord updatedRecord){

        return service.updateKyc(idNumber, updatedRecord);
    }

    @Operation(summary = "Get a KYC Record by ID number")
    @GetMapping("/search/{idNumber}")
    public KycRecord getKycByIdNumber(
            @PathVariable String idNumber){

        return service.getKycByIdNumber(idNumber);
    }

    // ---------------- New endpoints ----------------

    @Operation(summary = "Verify or reject a KYC Record (PENDING / VERIFIED / REJECTED)")
    @PutMapping("/status/{idNumber}")
    public KycRecord updateStatus(
            @PathVariable String idNumber,
            @Valid @RequestBody StatusUpdateRequest request) {
        return service.updateStatus(idNumber, request);
    }

    @Operation(summary = "Delete a KYC Record")
    @DeleteMapping("/delete/{idNumber}")
    public ResponseEntity<Void> deleteKyc(@PathVariable String idNumber) {
        service.deleteKyc(idNumber);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Dashboard counts: total, pending, verified, rejected")
    @GetMapping("/stats")
    public DashboardStatsResponse getStats() {
        return service.getStats();
    }
}
