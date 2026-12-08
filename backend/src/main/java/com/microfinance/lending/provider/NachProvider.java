package com.microfinance.lending.provider;

public interface NachProvider {
    String registerMandate(String accountNumber, String ifsc, java.math.BigDecimal maxAmount, String frequency);
}
