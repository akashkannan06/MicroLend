package com.microfinance.lending.service;

import com.microfinance.lending.dto.NachMandateRequest;
import com.microfinance.lending.dto.NachMandateResponse;
import com.microfinance.lending.dto.PaymentLinkRequest;
import com.microfinance.lending.dto.PaymentLinkResponse;

import java.util.UUID;

public interface PaymentCollectionService {
    PaymentLinkResponse generateUpiPaymentLink(PaymentLinkRequest request);
    PaymentLinkResponse simulateUpiPaymentSuccess(UUID linkId);
    
    NachMandateResponse registerNachMandate(NachMandateRequest request);
    NachMandateResponse simulateNachDebit(UUID mandateId);
}
