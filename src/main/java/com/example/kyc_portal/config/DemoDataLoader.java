package com.example.kyc_portal.config;

import com.example.kyc_portal.model.KycRecord;
import com.example.kyc_portal.repository.KycRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Adds a few SAMPLE (fictional) records the first time the app starts with an empty
 * database, so the dashboard and records table are not empty during a demo.
 * Turn it off with:  app.demo-data=false  in application.properties
 */
@Component
public class DemoDataLoader implements CommandLineRunner {

    private final KycRepository repo;
    private final boolean enabled;

    public DemoDataLoader(KycRepository repo, @Value("${app.demo-data:true}") boolean enabled) {
        this.repo = repo;
        this.enabled = enabled;
    }

    @Override
    public void run(String... args) {
        if (!enabled || repo.count() > 0) {
            return;   // never touch real data
        }
        repo.saveAll(List.of(
                sample("ABCPS1234K", "IDENTITY_PROOF", "PAN", "MR", "Rahul", "Sharma", "M",
                        "1998-04-12", "9876543210", "Ludhiana", "Punjab", "141001", "VERIFIED", null),
                sample("482913570246", "ADDRESS_PROOF", "Aadhaar Card Number", "MS", "Priya", "Verma", "F",
                        "2001-09-23", "9812345670", "Patiala", "Punjab", "147001", "PENDING", null),
                sample("BKDPK5678L", "IDENTITY_PROOF", "PAN", "MR", "Amit", "Kumar", "M",
                        "1995-01-30", "9988776655", "Chandigarh", "Chandigarh", "160017", "VERIFIED", null),
                sample("P7834521", "ADDRESS_PROOF", "Passport", "MRS", "Neha", "Gupta", "F",
                        "1992-12-05", "9123456780", "New Delhi", "Delhi", "110001", "REJECTED",
                        "Address on passport does not match the form"),
                sample("HR2620190012345", "ADDRESS_PROOF", "Driving License", "MR", "Rohit", "Singh", "M",
                        "1999-07-18", "9090909090", "Ambala", "Haryana", "133001", "PENDING", null),
                sample("CGHPA9012M", "IDENTITY_PROOF", "PAN", "MS", "Ananya", "Mehra", "F",
                        "2000-03-02", "9876501234", "Jaipur", "Rajasthan", "302001", "VERIFIED", null)
        ));
    }

    private KycRecord sample(String idNumber, String idType, String idName, String prefix,
                             String first, String last, String gender, String dob, String mobile,
                             String city, String state, String pin, String status, String remarks) {
        KycRecord r = new KycRecord();
        r.setIdNumber(idNumber);
        r.setIdType(idType);
        r.setIdName(idName);
        r.setClientType("IND");
        r.setPrefix(prefix);
        r.setFirstName(first);
        r.setLastName(last);
        r.setGender(gender);
        r.setDateOfBirth(LocalDate.parse(dob));
        r.setMobileNumber(mobile);
        r.setEmailAddress(first.toLowerCase() + "." + last.toLowerCase() + "@example.com");
        r.setAddressLine1("House No. 12, Main Road");
        r.setCity(city);
        r.setDistrict(city);
        r.setState(state);
        r.setCountry("India");
        r.setPinCode(pin);
        r.setStatus(status);
        r.setRemarks(remarks);
        return r;
    }
}
