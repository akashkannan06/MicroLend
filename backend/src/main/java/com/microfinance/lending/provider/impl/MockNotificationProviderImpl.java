package com.microfinance.lending.provider.impl;

import com.microfinance.lending.provider.NotificationProvider;
import org.springframework.stereotype.Service;

@Service
public class MockNotificationProviderImpl implements NotificationProvider {
    @Override
    public void sendSms(String mobileNumber, String message) {
        // Mocks sending SMS
        System.out.println("MOCK SMS to " + mobileNumber + ": " + message);
    }
}
