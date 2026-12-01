package com.example.kyc_portal.exception;

public class KycNotFoundException extends RuntimeException {
    public KycNotFoundException(String idNumber) {
        super("No KYC record found with ID number " + idNumber);
    }
}
