package com.microfinance.lending.provider;

public interface PaymentGatewayProvider {
    String initiateTransfer(String accountNumber, String ifsc, java.math.BigDecimal amount, String referenceNumber);
    String checkStatus(String referenceNumber);
}
