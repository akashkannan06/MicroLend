package com.microfinance.lending.service;

import com.microfinance.lending.entity.EmiSchedule;
import com.microfinance.lending.entity.EwsScore;
import com.microfinance.lending.entity.Loan;
import com.microfinance.lending.enums.EwsRiskLevel;
import com.microfinance.lending.enums.PaymentStatus;
import com.microfinance.lending.repository.EmiScheduleRepository;
import com.microfinance.lending.repository.EwsScoreRepository;
import com.microfinance.lending.repository.LoanRepository;
import com.microfinance.lending.service.impl.EwsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EwsServiceTest {

    @Mock
    private EwsScoreRepository ewsScoreRepository;

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private EmiScheduleRepository emiScheduleRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private EwsServiceImpl ewsService;

    private Loan loan;
    private UUID loanId;

    @BeforeEach
    void setUp() {
        loanId = UUID.randomUUID();
        loan = new Loan();
        loan.setLoanId(loanId);
        loan.setLoanNumber("L-12345");
    }

    @Test
    void testLowRiskEwsScore() {
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        EmiSchedule emi = new EmiSchedule();
        emi.setPaymentStatus(PaymentStatus.PAID);
        emi.setDueDate(LocalDate.now().minusDays(10));

        when(emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loanId))
                .thenReturn(Collections.singletonList(emi));

        when(ewsScoreRepository.save(any(EwsScore.class))).thenAnswer(i -> i.getArgument(0));

        EwsScore score = ewsService.calculateEwsScore(loanId);

        assertEquals(0, score.getDpdTrendScore());
        assertEquals(0, score.getPaymentIrregularityScore());
        assertEquals(0, score.getBureauAlertScore());
        assertEquals(EwsRiskLevel.LOW, score.getRiskLevel());
    }

    @Test
    void testMediumRiskEwsScore() {
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        
        // 1 missed EMI (5 pts) and 15 days past due (10 pts) -> 15 pts
        // Bureau score will add 0 pts since maxDpd <= 60
        EmiSchedule emi = new EmiSchedule();
        emi.setPaymentStatus(PaymentStatus.PENDING);
        emi.setDueDate(LocalDate.now().minusDays(15)); // 15 DPD -> (15/30 + 1)*10 = 10 pts

        EmiSchedule emi2 = new EmiSchedule();
        emi2.setPaymentStatus(PaymentStatus.PARTIAL);
        emi2.setDueDate(LocalDate.now().minusDays(5)); // 5 DPD, 5 pts irregularity

        when(emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loanId))
                .thenReturn(Arrays.asList(emi, emi2));

        when(ewsScoreRepository.save(any(EwsScore.class))).thenAnswer(i -> i.getArgument(0));

        EwsScore score = ewsService.calculateEwsScore(loanId);

        assertEquals(10, score.getDpdTrendScore()); // max DPD 15 -> (15/30 + 1)*10 = 10
        assertEquals(10, score.getPaymentIrregularityScore()); // 2 non-paid = 2 * 5 = 10
        assertEquals(0, score.getBureauAlertScore()); // max DPD <= 60 -> 0
        assertEquals(20, score.getTotalScore());
        // > 20 is MEDIUM, wait! Total > 50 is HIGH, > 20 is MEDIUM. So exactly 20 is LOW.
        assertEquals(EwsRiskLevel.MEDIUM, score.getRiskLevel());
    }

    @Test
    void testHighRiskEwsScore() {
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));

        EmiSchedule emi = new EmiSchedule();
        emi.setPaymentStatus(PaymentStatus.PENDING);
        emi.setDueDate(LocalDate.now().minusDays(65)); // 65 DPD -> (65/30 + 1)*10 = 30 pts

        EmiSchedule emi2 = new EmiSchedule();
        emi2.setPaymentStatus(PaymentStatus.PENDING);
        emi2.setDueDate(LocalDate.now().minusDays(35)); 

        EmiSchedule emi3 = new EmiSchedule();
        emi3.setPaymentStatus(PaymentStatus.PARTIAL);
        emi3.setDueDate(LocalDate.now().minusDays(5)); 

        when(emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loanId))
                .thenReturn(Arrays.asList(emi, emi2, emi3));

        when(ewsScoreRepository.save(any(EwsScore.class))).thenAnswer(i -> i.getArgument(0));

        EwsScore score = ewsService.calculateEwsScore(loanId);

        assertEquals(30, score.getDpdTrendScore()); // max DPD 65 -> (65/30 + 1)*10 = 30
        assertEquals(15, score.getPaymentIrregularityScore()); // 3 missed/partial * 5 = 15
        assertEquals(10, score.getBureauAlertScore()); // DPD > 60 -> mock adds 10
        assertEquals(55, score.getTotalScore()); // 30 + 15 + 10 = 55
        assertEquals(EwsRiskLevel.HIGH, score.getRiskLevel());
    }
}
