package com.microfinance.lending.provider.impl;

import com.microfinance.lending.provider.PaymentGatewayProvider;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class MockPaymentGatewayProviderImpl implements PaymentGatewayProvider {

    @Override
    public String initiateTransfer(String accountNumber, String ifsc, BigDecimal amount, String referenceNumber) {
        // Mocking a successful initiation response
        return "MOCK-TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Override
    public String checkStatus(String referenceNumber) {
        // Always returning SUCCESS for the mock
        return "SUCCESS";
    }
}
