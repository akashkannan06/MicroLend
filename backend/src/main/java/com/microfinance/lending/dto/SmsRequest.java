package com.microfinance.lending.dto;

import jakarta.validation.constraints.NotBlank;

public class SmsRequest {
    @NotBlank(message = "Mobile number is required")
    private String mobileNumber;

    @NotBlank(message = "Message is required")
    private String message;

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
