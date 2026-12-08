package com.microfinance.lending.exception;

public class KycVerificationException extends RuntimeException {
    public KycVerificationException(String message) {
        super(message);
    }
}
