package com.microfinance.lending.provider;

public interface NotificationProvider {
    void sendSms(String mobileNumber, String message);
}
