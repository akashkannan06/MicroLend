package com.microfinance.lending.exception;

public class OverIndebtednessException extends RuntimeException {
    public OverIndebtednessException(String message) {
        super(message);
    }
}
