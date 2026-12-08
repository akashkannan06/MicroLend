package com.microfinance.lending.provider.impl;

import com.microfinance.lending.provider.NachProvider;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class MockNachProviderImpl implements NachProvider {
    @Override
    public String registerMandate(String accountNumber, String ifsc, BigDecimal maxAmount, String frequency) {
        // Mock NACH registration response
        return "NACH-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
    }
}
