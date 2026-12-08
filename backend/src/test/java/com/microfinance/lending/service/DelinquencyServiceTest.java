package com.microfinance.lending.service;

import com.microfinance.lending.dto.DelinquencyResponse;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.DpdBucket;
import com.microfinance.lending.enums.PaymentStatus;
import com.microfinance.lending.enums.LoanStatus;
import com.microfinance.lending.repository.DelinquencyRecordRepository;
import com.microfinance.lending.repository.EmiScheduleRepository;
import com.microfinance.lending.repository.LoanRepository;
import com.microfinance.lending.service.impl.DelinquencyServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import com.microfinance.lending.dto.TrendReportResponse;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DelinquencyServiceTest {

    @Mock
    private LoanRepository loanRepository;
    @Mock
    private EmiScheduleRepository emiScheduleRepository;
    @Mock
    private DelinquencyRecordRepository delinquencyRepository;
    @Mock
    private NpaManagementService npaManagementService;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private DelinquencyServiceImpl delinquencyService;

    private Loan loan;
    private EmiSchedule emi1;
    private EmiSchedule emi2;

    @BeforeEach
    void setUp() {
        loan = new Loan();
        loan.setLoanId(UUID.randomUUID());
        loan.setLoanStatus(LoanStatus.ACTIVE);
        loan.setOutstandingPrincipal(new BigDecimal("10000.00"));

        Borrower borrower = new Borrower();
        borrower.setFullName("John Doe");
        loan.setBorrower(borrower);

        emi1 = new EmiSchedule();
        emi1.setInstallmentNumber(1);
        emi1.setDueDate(LocalDate.now().minusDays(45)); // 45 days past due
        emi1.setPaymentStatus(PaymentStatus.PENDING);
        emi1.setTotalDue(new BigDecimal("1000.00"));
        emi1.setTotalPaid(BigDecimal.ZERO);

        emi2 = new EmiSchedule();
        emi2.setInstallmentNumber(2);
        emi2.setDueDate(LocalDate.now().minusDays(15)); // 15 days past due
        emi2.setPaymentStatus(PaymentStatus.PENDING);
        emi2.setTotalDue(new BigDecimal("1000.00"));
        emi2.setTotalPaid(BigDecimal.ZERO);
    }

    @Test
    void testCalculateDpdForLoan_WithOverdueEmis() {
        when(loanRepository.findById(loan.getLoanId())).thenReturn(Optional.of(loan));
        when(emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loan.getLoanId()))
                .thenReturn(Arrays.asList(emi1, emi2));
        when(delinquencyRepository.findByLoan_LoanId(loan.getLoanId())).thenReturn(Optional.empty());
        when(delinquencyRepository.save(any(DelinquencyRecord.class))).thenAnswer(i -> i.getArguments()[0]);

        DelinquencyResponse response = delinquencyService.calculateDpdForLoan(loan.getLoanId());

        assertNotNull(response);
        assertEquals(45, response.getDaysPastDue()); // Based on oldest unpaid EMI
        assertEquals(new BigDecimal("2000.00"), response.getOverdueAmount());
        assertEquals(DpdBucket.THIRTY_ONE_TO_SIXTY, response.getDpdBucket());
        
        verify(npaManagementService, times(1)).evaluateNpaClassification(any());
        verify(auditService, times(1)).logAction(eq("LOAN"), eq(loan.getLoanId().toString()), eq("CALCULATE_DPD"), isNull(), anyString());
    }

    @Test
    void testCalculateDpdForLoan_NoOverdueEmis() {
        emi1.setDueDate(LocalDate.now().plusDays(15)); // Not due yet
        emi2.setDueDate(LocalDate.now().plusDays(45)); // Not due yet

        when(loanRepository.findById(loan.getLoanId())).thenReturn(Optional.of(loan));
        when(emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loan.getLoanId()))
                .thenReturn(Arrays.asList(emi1, emi2));
        when(delinquencyRepository.findByLoan_LoanId(loan.getLoanId())).thenReturn(Optional.empty());
        when(delinquencyRepository.save(any(DelinquencyRecord.class))).thenAnswer(i -> i.getArguments()[0]);

        DelinquencyResponse response = delinquencyService.calculateDpdForLoan(loan.getLoanId());

        assertNotNull(response);
        assertEquals(0, response.getDaysPastDue());
        assertEquals(BigDecimal.ZERO, response.getOverdueAmount());
        assertEquals(DpdBucket.ZERO, response.getDpdBucket());
    }

    @Test
    void testTrendReportCumulativePar() {
        DelinquencyRecord record1 = new DelinquencyRecord();
        record1.setLoan(loan);
        record1.setDaysPastDue(0); // PAR0
        record1.setOutstandingPrincipal(new BigDecimal("1000"));
        record1.setNpaClassification(com.microfinance.lending.enums.NpaClassification.STANDARD);

        Loan loan2 = new Loan();
        loan2.setLoanId(UUID.randomUUID());
        loan2.setLoanStatus(LoanStatus.ACTIVE);
        
        DelinquencyRecord record2 = new DelinquencyRecord();
        record2.setLoan(loan2);
        record2.setDaysPastDue(60); // > 30 -> PAR30
        record2.setOutstandingPrincipal(new BigDecimal("2000"));
        record2.setNpaClassification(com.microfinance.lending.enums.NpaClassification.STANDARD);
        record2.setOverdueAmount(new BigDecimal("100"));

        Loan loan3 = new Loan();
        loan3.setLoanId(UUID.randomUUID());
        loan3.setLoanStatus(LoanStatus.ACTIVE);
        
        DelinquencyRecord record3 = new DelinquencyRecord();
        record3.setLoan(loan3);
        record3.setDaysPastDue(91); // > 90 -> PAR30, PAR60, PAR90
        record3.setOutstandingPrincipal(new BigDecimal("3000"));
        record3.setNpaClassification(com.microfinance.lending.enums.NpaClassification.SUB_STANDARD);
        record3.setOverdueAmount(new BigDecimal("200"));

        when(delinquencyRepository.findAll()).thenReturn(Arrays.asList(record1, record2, record3));

        TrendReportResponse report = delinquencyService.getDelinquencyTrendReport(null, null, null, null, null);

        assertEquals(3, report.getTotalActiveLoans());
        assertEquals(2, report.getDelinquentLoansCount());
        assertEquals(1, report.getNpaCount());
        assertEquals(new BigDecimal("3000"), report.getNpaOutstandingAmount());
        assertEquals(new BigDecimal("300"), report.getTotalOverdueAmount());
        
        // PAR30 = sum of DPD > 30 (record2 + record3 = 5000)
        assertEquals(new BigDecimal("5000"), report.getPar30Amount());
        
        // PAR60 = sum of DPD > 60 (record3 = 3000)
        assertEquals(new BigDecimal("3000"), report.getPar60Amount());
        
        // PAR90 = sum of DPD > 90 (record3 = 3000)
        assertEquals(new BigDecimal("3000"), report.getPar90Amount());
    }
}
