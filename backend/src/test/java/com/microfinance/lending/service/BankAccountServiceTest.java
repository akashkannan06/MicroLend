package com.microfinance.lending.service;

import com.microfinance.lending.dto.BankAccountRequest;
import com.microfinance.lending.dto.BankAccountResponse;
import com.microfinance.lending.entity.BankAccount;
import com.microfinance.lending.entity.Borrower;
import com.microfinance.lending.enums.VerificationStatus;
import com.microfinance.lending.provider.PennyDropProvider;
import com.microfinance.lending.repository.BankAccountRepository;
import com.microfinance.lending.repository.BorrowerRepository;
import com.microfinance.lending.service.impl.BankAccountServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class BankAccountServiceTest {

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private BorrowerRepository borrowerRepository;

    @Mock
    private PennyDropProvider pennyDropProvider;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private BankAccountServiceImpl bankAccountService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testAddBankAccount_Success() {
        UUID borrowerId = UUID.randomUUID();
        BankAccountRequest request = new BankAccountRequest();
        request.setBorrowerId(borrowerId);
        request.setAccountNumber("1234567890");
        request.setIfscCode("HDFC0001234");
        request.setBankName("HDFC Bank");
        request.setAccountHolderName("John Doe");

        Borrower borrower = new Borrower();
        borrower.setId(borrowerId);

        BankAccount saved = new BankAccount();
        saved.setBankAccountId(UUID.randomUUID());
        saved.setBorrower(borrower);
        saved.setAccountNumber("1234567890");
        saved.setIfscCode("HDFC0001234");
        saved.setBankName("HDFC Bank");
        saved.setVerificationStatus(VerificationStatus.PENDING);

        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(bankAccountRepository.save(any(BankAccount.class))).thenReturn(saved);

        BankAccountResponse response = bankAccountService.addBankAccount(request);

        assertNotNull(response);
        assertEquals(saved.getBankAccountId(), response.getBankAccountId());
        assertEquals(VerificationStatus.PENDING, response.getVerificationStatus());
        verify(auditService, times(1)).logAction(eq("BankAccount"), anyString(), eq("BANK_ACCOUNT_ADDED"), any(), anyString());
    }

    @Test
    public void testVerifyBankAccount_Success() {
        UUID bankAccountId = UUID.randomUUID();
        BankAccount account = new BankAccount();
        account.setBankAccountId(bankAccountId);
        account.setAccountNumber("1234567890");
        account.setIfscCode("HDFC0001234");
        
        Borrower borrower = new Borrower();
        borrower.setId(UUID.randomUUID());
        account.setBorrower(borrower);
        account.setVerificationStatus(VerificationStatus.PENDING);

        when(bankAccountRepository.findById(bankAccountId)).thenReturn(Optional.of(account));
        when(pennyDropProvider.verifyAccount("1234567890", "HDFC0001234"))
                .thenReturn(new PennyDropProvider.PennyDropResult(true, "Mock Holder", "PD-1234"));
        when(bankAccountRepository.save(any(BankAccount.class))).thenReturn(account);

        BankAccountResponse response = bankAccountService.verifyBankAccount(bankAccountId);

        assertEquals(VerificationStatus.VERIFIED, response.getVerificationStatus());
        assertEquals("PD-1234", response.getPennyDropRef());
        verify(auditService, times(1)).logAction(eq("BankAccount"), anyString(), eq("BANK_VERIFIED"), any(), anyString());
    }
}
