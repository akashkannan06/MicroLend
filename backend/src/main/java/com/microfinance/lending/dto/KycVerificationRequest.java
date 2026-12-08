package com.microfinance.lending.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

public class KycVerificationRequest {

    private UUID borrowerId;

    @NotBlank(message = "OTP is required")
    private String otp;

    public KycVerificationRequest() {}

    public UUID getBorrowerId() { return borrowerId; }
    public void setBorrowerId(UUID borrowerId) { this.borrowerId = borrowerId; }
    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }
}
