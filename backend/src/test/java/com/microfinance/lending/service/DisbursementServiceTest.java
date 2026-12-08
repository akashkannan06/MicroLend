package com.microfinance.lending.service;

import com.microfinance.lending.dto.DisbursementRequest;
import com.microfinance.lending.dto.DisbursementResponse;
import com.microfinance.lending.entity.BankAccount;
import com.microfinance.lending.entity.Branch;
import com.microfinance.lending.entity.DisbursementTransaction;
import com.microfinance.lending.entity.Loan;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.enums.DisbursementMode;
import com.microfinance.lending.enums.DisbursementStatus;
import com.microfinance.lending.enums.LoanStatus;
import com.microfinance.lending.enums.VerificationStatus;
import com.microfinance.lending.provider.PaymentGatewayProvider;
import com.microfinance.lending.repository.BankAccountRepository;
import com.microfinance.lending.repository.DisbursementBatchRepository;
import com.microfinance.lending.repository.DisbursementTransactionRepository;
import com.microfinance.lending.repository.LoanRepository;
import com.microfinance.lending.repository.UserRepository;
import com.microfinance.lending.repository.BranchRepository;
import com.microfinance.lending.repository.LoanApplicationRepository;
import com.microfinance.lending.service.impl.DisbursementServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class DisbursementServiceTest {

    @Mock
    private DisbursementTransactionRepository disbursementTransactionRepository;
    @Mock
    private DisbursementBatchRepository disbursementBatchRepository;
    @Mock
    private LoanRepository loanRepository;
    @Mock
    private LoanApplicationRepository loanApplicationRepository;
    @Mock
    private BankAccountRepository bankAccountRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private BranchRepository branchRepository;
    @Mock
    private PaymentGatewayProvider paymentGatewayProvider;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private DisbursementServiceImpl disbursementService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testInitiateDisbursement_Neft_Success() {
        UUID loanId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        DisbursementRequest req = new DisbursementRequest();
        req.setLoanId(loanId);
        req.setAmount(new BigDecimal("10000"));
        req.setMode(DisbursementMode.NEFT);
        req.setInitiatedBy(userId);
        req.setBankAccountId(bankAccountId);

        Loan loan = new Loan();
        loan.setLoanId(loanId);
        loan.setLoanStatus(LoanStatus.PENDING_DISBURSEMENT);

        BankAccount bankAccount = new BankAccount();
        bankAccount.setBankAccountId(bankAccountId);
        bankAccount.setVerificationStatus(VerificationStatus.VERIFIED);
        bankAccount.setAccountNumber("123");
        bankAccount.setIfscCode("IFSC");

        User user = new User();
        user.setId(userId);

        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(bankAccountRepository.findById(bankAccountId)).thenReturn(Optional.of(bankAccount));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(disbursementTransactionRepository.findByLoan_LoanId(loanId)).thenReturn(Collections.emptyList());
        
        when(paymentGatewayProvider.initiateTransfer(anyString(), anyString(), any(), anyString())).thenReturn("GATEWAY_REF");
        
        DisbursementTransaction txn = new DisbursementTransaction();
        txn.setDisbursementId(UUID.randomUUID());
        txn.setLoan(loan);
        txn.setInitiatedBy(user);
        txn.setMode(DisbursementMode.NEFT);
        txn.setStatus(DisbursementStatus.PROCESSING);
        when(disbursementTransactionRepository.save(any(DisbursementTransaction.class))).thenReturn(txn);

        DisbursementResponse res = disbursementService.initiateDisbursement(req);

        assertNotNull(res);
        assertEquals(DisbursementStatus.PROCESSING, res.getStatus());
        verify(paymentGatewayProvider, times(1)).initiateTransfer(anyString(), anyString(), any(), anyString());
    }

    @Test
    public void testInitiateDisbursement_UnverifiedBank_ThrowsException() {
        UUID loanId = UUID.randomUUID();
        UUID bankAccountId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        DisbursementRequest req = new DisbursementRequest();
        req.setLoanId(loanId);
        req.setAmount(new BigDecimal("10000"));
        req.setMode(DisbursementMode.NEFT);
        req.setInitiatedBy(userId);
        req.setBankAccountId(bankAccountId);

        Loan loan = new Loan();
        loan.setLoanId(loanId);
        loan.setLoanStatus(LoanStatus.PENDING_DISBURSEMENT);

        BankAccount bankAccount = new BankAccount();
        bankAccount.setBankAccountId(bankAccountId);
        bankAccount.setVerificationStatus(VerificationStatus.PENDING); // Not verified

        User user = new User();
        user.setId(userId);

        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(bankAccountRepository.findById(bankAccountId)).thenReturn(Optional.of(bankAccount));
        when(disbursementTransactionRepository.findByLoan_LoanId(loanId)).thenReturn(Collections.emptyList());

        assertThrows(IllegalStateException.class, () -> disbursementService.initiateDisbursement(req));
    }
}
