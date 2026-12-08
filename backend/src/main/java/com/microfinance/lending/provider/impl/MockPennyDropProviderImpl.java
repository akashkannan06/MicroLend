package com.microfinance.lending.provider.impl;

import com.microfinance.lending.provider.PennyDropProvider;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class MockPennyDropProviderImpl implements PennyDropProvider {

    @Override
    public PennyDropResult verifyAccount(String accountNumber, String ifsc) {
        // Mock verification based on length for demonstration
        if (accountNumber != null && accountNumber.length() > 5) {
            return new PennyDropResult(true, "MOCK HOLDER NAME", "PD-" + UUID.randomUUID().toString().substring(0, 8));
        }
        return new PennyDropResult(false, null, "PD-" + UUID.randomUUID().toString().substring(0, 8));
    }
}
