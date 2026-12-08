package com.microfinance.lending.service;

import com.microfinance.lending.dto.NachMandateRequest;
import com.microfinance.lending.dto.NachMandateResponse;
import com.microfinance.lending.dto.PaymentLinkRequest;
import com.microfinance.lending.dto.PaymentLinkResponse;
import com.microfinance.lending.entity.BankAccount;
import com.microfinance.lending.entity.Borrower;
import com.microfinance.lending.entity.Loan;
import com.microfinance.lending.entity.NachMandate;
import com.microfinance.lending.entity.UpiPaymentLink;
import com.microfinance.lending.enums.MandateStatus;
import com.microfinance.lending.enums.PaymentLinkStatus;
import com.microfinance.lending.enums.VerificationStatus;
import com.microfinance.lending.provider.NachProvider;
import com.microfinance.lending.provider.NotificationProvider;
import com.microfinance.lending.repository.BankAccountRepository;
import com.microfinance.lending.repository.LoanRepository;
import com.microfinance.lending.repository.NachMandateRepository;
import com.microfinance.lending.repository.UpiPaymentLinkRepository;
import com.microfinance.lending.service.impl.PaymentCollectionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class PaymentCollectionServiceTest {

    @Mock
    private UpiPaymentLinkRepository upiPaymentLinkRepository;
    @Mock
    private NachMandateRepository nachMandateRepository;
    @Mock
    private LoanRepository loanRepository;
    @Mock
    private BankAccountRepository bankAccountRepository;
    @Mock
    private LoanService loanService;
    @Mock
    private NotificationProvider notificationProvider;
    @Mock
    private NachProvider nachProvider;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private PaymentCollectionServiceImpl paymentCollectionService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGenerateUpiPaymentLink_Success() {
        UUID loanId = UUID.randomUUID();
        PaymentLinkRequest req = new PaymentLinkRequest();
        req.setLoanId(loanId);
        req.setAmount(new BigDecimal("1000"));

        Loan loan = new Loan();
        loan.setLoanId(loanId);
        loan.setLoanNumber("LN-123");
        Borrower b = new Borrower();
        b.setMobile("9999999999");
        loan.setBorrower(b);

        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));

        UpiPaymentLink link = new UpiPaymentLink();
        link.setLinkId(UUID.randomUUID());
        link.setLoan(loan);
        link.setAmount(req.getAmount());
        link.setStatus(PaymentLinkStatus.ACTIVE);
        link.setLinkUrl("http://mock");
        link.setExpiryDate(LocalDateTime.now().plusDays(1));

        when(upiPaymentLinkRepository.save(any(UpiPaymentLink.class))).thenReturn(link);

        PaymentLinkResponse res = paymentCollectionService.generateUpiPaymentLink(req);

        assertNotNull(res);
        assertEquals(PaymentLinkStatus.ACTIVE, res.getStatus());
        verify(notificationProvider, times(1)).sendSms(eq("9999999999"), anyString());
    }

    @Test
    public void testRegisterNachMandate_UnverifiedBank_ThrowsException() {
        UUID loanId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();

        NachMandateRequest req = new NachMandateRequest();
        req.setLoanId(loanId);
        req.setBankAccountId(bankAccountId);
        req.setMaxAmount(new BigDecimal("5000"));
        req.setFrequency("MONTHLY");
        req.setStartDate(LocalDate.now());
        req.setEndDate(LocalDate.now().plusYears(1));

        Loan loan = new Loan();
        loan.setLoanId(loanId);

        BankAccount account = new BankAccount();
        account.setBankAccountId(bankAccountId);
        account.setVerificationStatus(VerificationStatus.PENDING); // Not verified

        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(bankAccountRepository.findById(bankAccountId)).thenReturn(Optional.of(account));

        assertThrows(IllegalStateException.class, () -> paymentCollectionService.registerNachMandate(req));
    }
}
