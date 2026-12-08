package com.microfinance.lending.service;

import com.microfinance.lending.dto.WriteOffRecoveryRequest;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.ApprovalStatus;
import com.microfinance.lending.enums.LoanStatus;
import com.microfinance.lending.enums.NpaClassification;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.service.impl.NpaManagementServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NpaManagementServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private DelinquencyRecordRepository delinquencyRepository;

    @Mock
    private LegalNoticeRepository legalNoticeRepository;

    @Mock
    private WriteOffRequestRepository writeOffRepository;

    @Mock
    private WriteOffRecoveryRepository writeOffRecoveryRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private NpaManagementServiceImpl npaService;

    private UUID loanId;
    private Loan loan;
    private DelinquencyRecord record;

    @BeforeEach
    void setUp() {
        loanId = UUID.randomUUID();
        loan = new Loan();
        loan.setLoanId(loanId);
        loan.setLoanNumber("L-999");
        loan.setLoanStatus(LoanStatus.ACTIVE);

        record = new DelinquencyRecord();
        record.setLoan(loan);
        record.setDaysPastDue(90);
    }

    @Test
    void testGenerateLegalNoticeRejectsBelow90Dpd() {
        record.setDaysPastDue(89);

        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(delinquencyRepository.findByLoan_LoanId(loanId)).thenReturn(Optional.of(record));

        assertThrows(IllegalArgumentException.class, () -> {
            npaService.generateLegalNotice(loanId, "admin1");
        });
    }

    @Test
    void testGenerateLegalNoticeAllows90PlusDpd() {
        record.setDaysPastDue(91);
        User admin = new User();
        admin.setUsername("admin1");

        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(delinquencyRepository.findByLoan_LoanId(loanId)).thenReturn(Optional.of(record));
        when(userRepository.findByUsername("admin1")).thenReturn(Optional.of(admin));
        when(legalNoticeRepository.save(any(LegalNotice.class))).thenAnswer(i -> i.getArgument(0));

        LegalNotice notice = npaService.generateLegalNotice(loanId, "admin1");

        assertEquals(ApprovalStatus.REQUESTED, notice.getApprovalStatus());
        assertEquals("GENERATED", notice.getStatus().name());
    }

    @Test
    void testApproveLegalNotice() {
        UUID noticeId = UUID.randomUUID();
        LegalNotice notice = new LegalNotice();
        notice.setNoticeId(noticeId);
        notice.setApprovalStatus(ApprovalStatus.REQUESTED);
        notice.setLoan(loan);

        User admin = new User();
        admin.setUsername("admin1");

        when(legalNoticeRepository.findById(noticeId)).thenReturn(Optional.of(notice));
        when(userRepository.findByUsername("admin1")).thenReturn(Optional.of(admin));
        when(legalNoticeRepository.save(any(LegalNotice.class))).thenAnswer(i -> i.getArgument(0));

        LegalNotice approved = npaService.approveLegalNotice(noticeId, "admin1");

        assertEquals(ApprovalStatus.APPROVED, approved.getApprovalStatus());
        verify(auditService, times(1)).logAction(anyString(), anyString(), anyString(), any(), any(), anyString());
    }

    @Test
    void testWriteOffRecovery() {
        loan.setLoanStatus(LoanStatus.WRITTEN_OFF);
        loan.setOutstandingPrincipal(new BigDecimal("5000"));

        User officer = new User();
        officer.setUsername("officer1");
        
        WriteOffRecoveryRequest request = new WriteOffRecoveryRequest();
        request.setLoanId(loanId);
        request.setRecoveryAmount(new BigDecimal("2000"));

        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(userRepository.findByUsername("officer1")).thenReturn(Optional.of(officer));
        when(writeOffRecoveryRepository.save(any(WriteOffRecovery.class))).thenAnswer(i -> i.getArgument(0));

        WriteOffRecovery recovery = npaService.recordWriteOffRecovery(request, "officer1");

        assertEquals(new BigDecimal("2000"), recovery.getRecoveryAmount());
    }

    @Test
    void testWriteOffRecoveryInvalidLoanStatus() {
        loan.setLoanStatus(LoanStatus.ACTIVE); // Not WRITTEN_OFF

        User officer = new User();
        officer.setUsername("officer1");

        WriteOffRecoveryRequest request = new WriteOffRecoveryRequest();
        request.setLoanId(loanId);
        request.setRecoveryAmount(new BigDecimal("2000"));

        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(userRepository.findByUsername("officer1")).thenReturn(Optional.of(officer));

        assertThrows(IllegalStateException.class, () -> {
            npaService.recordWriteOffRecovery(request, "officer1");
        });
    }

    @Test
    void testManualNpaClassify() {
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(delinquencyRepository.findByLoan_LoanId(loanId)).thenReturn(Optional.of(record));

        Loan updated = npaService.manualNpaClassify(loanId, NpaClassification.LOSS, "admin1");

        assertEquals(NpaClassification.LOSS, record.getNpaClassification());
        verify(delinquencyRepository, times(1)).save(record);
        verify(auditService, times(1)).logAction(anyString(), anyString(), anyString(), anyString(), anyString());
    }
}
