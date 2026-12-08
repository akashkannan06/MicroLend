package com.microfinance.lending.exception;

public class BureauApiTimeoutException extends RuntimeException {
    public BureauApiTimeoutException(String message) {
        super(message);
    }
}
