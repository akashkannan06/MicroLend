package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.NachMandateRequest;
import com.microfinance.lending.dto.NachMandateResponse;
import com.microfinance.lending.dto.PaymentLinkRequest;
import com.microfinance.lending.dto.PaymentLinkResponse;
import com.microfinance.lending.dto.RepaymentRequest;
import com.microfinance.lending.entity.BankAccount;
import com.microfinance.lending.entity.Loan;
import com.microfinance.lending.entity.NachMandate;
import com.microfinance.lending.entity.UpiPaymentLink;
import com.microfinance.lending.enums.MandateStatus;
import com.microfinance.lending.enums.PaymentLinkStatus;
import com.microfinance.lending.enums.VerificationStatus;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.provider.NachProvider;
import com.microfinance.lending.provider.NotificationProvider;
import com.microfinance.lending.repository.BankAccountRepository;
import com.microfinance.lending.repository.LoanRepository;
import com.microfinance.lending.repository.NachMandateRepository;
import com.microfinance.lending.repository.UpiPaymentLinkRepository;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.PaymentCollectionService;
import com.microfinance.lending.service.LoanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentCollectionServiceImpl implements PaymentCollectionService {

    private final UpiPaymentLinkRepository upiPaymentLinkRepository;
    private final NachMandateRepository nachMandateRepository;
    private final LoanRepository loanRepository;
    private final BankAccountRepository bankAccountRepository;
    private final LoanService loanService;
    private final NotificationProvider notificationProvider;
    private final NachProvider nachProvider;
    private final AuditService auditService;

    public PaymentCollectionServiceImpl(UpiPaymentLinkRepository upiPaymentLinkRepository,
                                        NachMandateRepository nachMandateRepository,
                                        LoanRepository loanRepository,
                                        BankAccountRepository bankAccountRepository,
                                        LoanService loanService,
                                        NotificationProvider notificationProvider,
                                        NachProvider nachProvider,
                                        AuditService auditService) {
        this.upiPaymentLinkRepository = upiPaymentLinkRepository;
        this.nachMandateRepository = nachMandateRepository;
        this.loanRepository = loanRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.loanService = loanService;
        this.notificationProvider = notificationProvider;
        this.nachProvider = nachProvider;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public PaymentLinkResponse generateUpiPaymentLink(PaymentLinkRequest request) {
        Loan loan = loanRepository.findById(request.getLoanId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        UpiPaymentLink link = new UpiPaymentLink();
        link.setLoan(loan);
        link.setAmount(request.getAmount());
        link.setExpiryDate(LocalDateTime.now().plusHours(24));
        link.setLinkUrl("https://pay.mockgateway.com/" + UUID.randomUUID().toString());
        link.setStatus(PaymentLinkStatus.ACTIVE);

        UpiPaymentLink saved = upiPaymentLinkRepository.save(link);

        notificationProvider.sendSms(loan.getBorrower().getMobile(), "Your EMI payment link for Loan " + loan.getLoanNumber() + " is: " + saved.getLinkUrl());
        auditService.logAction("UpiPaymentLink", saved.getLinkId().toString(), "UPI_LINK_GENERATED", null, "Generated UPI payment link");

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public PaymentLinkResponse simulateUpiPaymentSuccess(UUID linkId) {
        UpiPaymentLink link = upiPaymentLinkRepository.findById(linkId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment link not found"));

        if (link.getStatus() != PaymentLinkStatus.ACTIVE || link.getExpiryDate().isBefore(LocalDateTime.now())) {
            if (link.getStatus() == PaymentLinkStatus.ACTIVE) {
                link.setStatus(PaymentLinkStatus.EXPIRED);
                upiPaymentLinkRepository.save(link);
            }
            throw new IllegalStateException("Payment link is expired or already processed.");
        }

        link.setStatus(PaymentLinkStatus.PAID);
        link.setTransactionReference("UPI-TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        upiPaymentLinkRepository.save(link);

        // Delegate financial posting to FR5 LoanService
        RepaymentRequest repaymentRequest = new RepaymentRequest();
        repaymentRequest.setPaymentAmount(link.getAmount());
        repaymentRequest.setPaymentMode("UPI");
        repaymentRequest.setReceiptNumber(link.getTransactionReference());
        repaymentRequest.setTransactionRef(link.getTransactionReference());
        repaymentRequest.setPaymentDate(LocalDate.now());
        repaymentRequest.setCollectionDate(LocalDate.now());
        
        loanService.recordRepayment(link.getLoan().getLoanId(), repaymentRequest, "SYSTEM");

        auditService.logAction("UpiPaymentLink", link.getLinkId().toString(), "UPI_PAYMENT_SUCCESS", null, "Successfully processed UPI payment");

        return mapToResponse(link);
    }

    @Override
    @Transactional
    public NachMandateResponse registerNachMandate(NachMandateRequest request) {
        Loan loan = loanRepository.findById(request.getLoanId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        BankAccount bankAccount = bankAccountRepository.findById(request.getBankAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Bank account not found"));

        if (bankAccount.getVerificationStatus() != VerificationStatus.VERIFIED) {
            throw new IllegalStateException("Bank account must be verified before NACH registration.");
        }

        NachMandate mandate = new NachMandate();
        mandate.setLoan(loan);
        mandate.setBankAccount(bankAccount);
        mandate.setMaxAmount(request.getMaxAmount());
        mandate.setFrequency(request.getFrequency());
        mandate.setStartDate(request.getStartDate());
        mandate.setEndDate(request.getEndDate());
        
        String ref = nachProvider.registerMandate(bankAccount.getAccountNumber(), bankAccount.getIfscCode(), request.getMaxAmount(), request.getFrequency());
        mandate.setMandateReference(ref);
        mandate.setStatus(MandateStatus.REGISTERED);

        NachMandate saved = nachMandateRepository.save(mandate);
        auditService.logAction("NachMandate", saved.getMandateId().toString(), "NACH_REGISTERED", null, "Registered NACH Mandate");

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public NachMandateResponse simulateNachDebit(UUID mandateId) {
        NachMandate mandate = nachMandateRepository.findById(mandateId)
                .orElseThrow(() -> new ResourceNotFoundException("Mandate not found"));

        if (mandate.getStatus() != MandateStatus.REGISTERED) {
            throw new IllegalStateException("Mandate is not active/registered.");
        }

        // Simulating the debit of standard EMI amount from FR5
        // Ideally we would query EmiSchedule here, for simulation we assume 1000
        BigDecimal emiAmount = mandate.getLoan().getPrincipalAmount().divide(new BigDecimal(12), 2, java.math.RoundingMode.HALF_UP);
        
        // Delegate to FR5 LoanService
        String txnRef = "NACH-TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        RepaymentRequest repaymentRequest = new RepaymentRequest();
        repaymentRequest.setPaymentAmount(emiAmount);
        repaymentRequest.setPaymentMode("NACH");
        repaymentRequest.setReceiptNumber(txnRef);
        repaymentRequest.setTransactionRef(txnRef);
        repaymentRequest.setPaymentDate(LocalDate.now());
        repaymentRequest.setCollectionDate(LocalDate.now());
        
        loanService.recordRepayment(mandate.getLoan().getLoanId(), repaymentRequest, "SYSTEM");

        auditService.logAction("NachMandate", mandate.getMandateId().toString(), "NACH_DEBIT_SUCCESS", null, "Successfully simulated NACH debit");

        return mapToResponse(mandate);
    }

    private PaymentLinkResponse mapToResponse(UpiPaymentLink link) {
        PaymentLinkResponse response = new PaymentLinkResponse();
        response.setLinkId(link.getLinkId());
        response.setLoanId(link.getLoan().getLoanId());
        response.setAmount(link.getAmount());
        response.setStatus(link.getStatus());
        response.setLinkUrl(link.getLinkUrl());
        response.setTransactionReference(link.getTransactionReference());
        response.setExpiryDate(link.getExpiryDate());
        return response;
    }

    private NachMandateResponse mapToResponse(NachMandate mandate) {
        NachMandateResponse response = new NachMandateResponse();
        response.setMandateId(mandate.getMandateId());
        response.setLoanId(mandate.getLoan().getLoanId());
        response.setBankAccountId(mandate.getBankAccount().getBankAccountId());
        response.setMandateReference(mandate.getMandateReference());
        response.setStatus(mandate.getStatus());
        response.setMaxAmount(mandate.getMaxAmount());
        response.setFrequency(mandate.getFrequency());
        response.setStartDate(mandate.getStartDate());
        response.setEndDate(mandate.getEndDate());
        return response;
    }
}
