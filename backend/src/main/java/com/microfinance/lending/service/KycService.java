package com.microfinance.lending.service;

import com.microfinance.lending.enums.KycStatus;

import java.util.UUID;

public interface KycService {
    KycStatus verifyKyc(UUID borrowerId, String otp);
    KycStatus getKycStatus(UUID borrowerId);
}
