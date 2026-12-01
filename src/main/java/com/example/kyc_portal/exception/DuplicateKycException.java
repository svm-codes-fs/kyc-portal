package com.example.kyc_portal.exception;

public class DuplicateKycException extends RuntimeException {
    public DuplicateKycException(String idNumber) {
        super("A KYC record with ID number " + idNumber + " already exists");
    }
}
