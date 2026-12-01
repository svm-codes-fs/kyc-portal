package com.example.kyc_portal.service;

import com.example.kyc_portal.DTO.DashboardStatsResponse;
import com.example.kyc_portal.DTO.KycSearchRequest;
import com.example.kyc_portal.DTO.StatusUpdateRequest;
import com.example.kyc_portal.exception.DuplicateKycException;
import com.example.kyc_portal.exception.KycNotFoundException;
import com.example.kyc_portal.model.KycRecord;
import com.example.kyc_portal.repository.KycRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class KycService {

    private static final Set<String> ALLOWED_STATUS = Set.of("PENDING", "VERIFIED", "REJECTED");

    private final KycRepository repo;

    // Constructor injection: Spring passes the repository in when it creates the service
    public KycService(KycRepository repo) {
        this.repo = repo;
    }

    public KycRecord createKyc(KycRecord record) {
        // Earlier, saving an existing ID silently overwrote the old record
        if (repo.existsById(record.getIdNumber())) {
            throw new DuplicateKycException(record.getIdNumber());
        }
        // Every new record starts in the PENDING state
        record.setStatus("PENDING");
        record.setRemarks(null);
        return repo.save(record);
    }

    public List<KycRecord> getAllKyc() {
        return repo.findAll();
    }

    public KycRecord updateKyc(String idNumber, KycRecord updatedRecord){

        Optional<KycRecord> existingRecord =
                repo.findByIdNumber(idNumber);

        if(existingRecord.isPresent()){

            KycRecord record = existingRecord.get();

            record.setClientType(updatedRecord.getClientType());
            record.setIdType(updatedRecord.getIdType());
            record.setIdName(updatedRecord.getIdName());
            record.setFirstName(updatedRecord.getFirstName());
            record.setMiddleName(updatedRecord.getMiddleName());
            record.setLastName(updatedRecord.getLastName());

            record.setPrefix(updatedRecord.getPrefix());   // was missing earlier
            record.setGender(updatedRecord.getGender());
            record.setDateOfBirth(updatedRecord.getDateOfBirth());

            record.setRelationshipType(updatedRecord.getRelationshipType());
            record.setRelatedPersonPrefix(
                    updatedRecord.getRelatedPersonPrefix());
            record.setRelatedPersonFirstName(
                    updatedRecord.getRelatedPersonFirstName());

            record.setRelatedPersonMiddleName(
                    updatedRecord.getRelatedPersonMiddleName());

            record.setRelatedPersonLastName(
                    updatedRecord.getRelatedPersonLastName());

            record.setMobileNumber(
                    updatedRecord.getMobileNumber());

            record.setEmailAddress(
                    updatedRecord.getEmailAddress());

            record.setAddressLine1(
                    updatedRecord.getAddressLine1());

            record.setCity(
                    updatedRecord.getCity());

            record.setDistrict(
                    updatedRecord.getDistrict());

            record.setState(
                    updatedRecord.getState());

            record.setCountry(
                    updatedRecord.getCountry());

            record.setPinCode(
                    updatedRecord.getPinCode());

            record.setCorrespondenceAddressLine1(
                    updatedRecord.getCorrespondenceAddressLine1());

            record.setCorrespondenceCity(
                    updatedRecord.getCorrespondenceCity());

            record.setCorrespondenceDistrict(
                    updatedRecord.getCorrespondenceDistrict());

            record.setCorrespondenceState(
                    updatedRecord.getCorrespondenceState());

            record.setCorrespondenceCountry(
                    updatedRecord.getCorrespondenceCountry());

            record.setCorrespondencePinCode(
                    updatedRecord.getCorrespondencePinCode());

            return repo.save(record);
        }

        // Earlier this returned null (HTTP 200 with an empty body), so the UI showed "success"
        throw new KycNotFoundException(idNumber);
    }

    public KycRecord searchKyc(KycSearchRequest request) {

        // Earlier a missing date caused a NullPointerException -> HTTP 500
        if (request.getDateOfBirth() == null || request.getDateOfBirth().isBlank()) {
            throw new IllegalArgumentException("Date of birth is required");
        }
        LocalDate dateOfBirth = LocalDate
                .parse(request.getDateOfBirth());

        return repo.searchKyc(
                request.getIdType(),
                request.getIdName(),
                request.getIdNumber(),
                request.getFirstName(),
                request.getLastName(),
                request.getGender(),
                dateOfBirth
        ).orElse(null);
    }
    public KycRecord getKycByIdNumber(String idNumber){

        return repo.findByIdNumber(idNumber)
                .orElseThrow(() -> new KycNotFoundException(idNumber));
    }

    // ---------------- New features ----------------

    public KycRecord updateStatus(String idNumber, StatusUpdateRequest request) {
        KycRecord record = repo.findByIdNumber(idNumber)
                .orElseThrow(() -> new KycNotFoundException(idNumber));

        String status = request.getStatus().trim().toUpperCase();
        if (!ALLOWED_STATUS.contains(status)) {
            throw new IllegalArgumentException("Status must be PENDING, VERIFIED or REJECTED");
        }
        String remarks = request.getRemarks() == null ? null : request.getRemarks().trim();
        if (status.equals("REJECTED") && (remarks == null || remarks.isEmpty())) {
            throw new IllegalArgumentException("Please give a reason for rejecting this KYC");
        }

        record.setStatus(status);
        record.setRemarks(remarks == null || remarks.isEmpty() ? null : remarks);
        return repo.save(record);
    }

    public void deleteKyc(String idNumber) {
        if (!repo.existsById(idNumber)) {
            throw new KycNotFoundException(idNumber);
        }
        repo.deleteById(idNumber);
    }

    public DashboardStatsResponse getStats() {
        long total = repo.count();
        long verified = repo.countByStatus("VERIFIED");
        long rejected = repo.countByStatus("REJECTED");
        // anything not verified/rejected (including old rows with no status) is pending
        long pending = total - verified - rejected;
        return new DashboardStatsResponse(total, pending, verified, rejected);
    }
}
