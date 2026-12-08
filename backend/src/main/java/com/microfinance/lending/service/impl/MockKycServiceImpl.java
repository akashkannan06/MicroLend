package com.microfinance.lending.service.impl;

import com.microfinance.lending.entity.Borrower;
import com.microfinance.lending.enums.KycStatus;
import com.microfinance.lending.exception.KycVerificationException;
import com.microfinance.lending.repository.BorrowerRepository;
import com.microfinance.lending.service.KycService;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MockKycServiceImpl implements KycService {

    private final BorrowerRepository borrowerRepository;

    public MockKycServiceImpl(BorrowerRepository borrowerRepository) {
        this.borrowerRepository = borrowerRepository;
    }

    @Override
    public KycStatus verifyKyc(UUID borrowerId, String otp) {
        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new IllegalArgumentException("Borrower not found"));

        if ("000000".equals(otp)) {
            borrower.setKycStatus(KycStatus.REJECTED);
            borrower.setKycRejectionReason("MOCK: Simulated OTP failure");
            borrowerRepository.save(borrower);
            throw new KycVerificationException("Aadhaar eKYC OTP failure");
        }

        borrower.setKycStatus(KycStatus.VERIFIED);
        borrower.setKycRejectionReason(null);
        borrowerRepository.save(borrower);
        return KycStatus.VERIFIED;
    }

    @Override
    public KycStatus getKycStatus(UUID borrowerId) {
        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new IllegalArgumentException("Borrower not found"));
        return borrower.getKycStatus();
    }
}
