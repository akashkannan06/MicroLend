package com.microfinance.lending.service;

import com.microfinance.lending.dto.RestructuringRequestDto;
import com.microfinance.lending.entity.EmiSchedule;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.entity.Loan;
import com.microfinance.lending.entity.RestructuringRequest;
import com.microfinance.lending.enums.InterestMethod;
import com.microfinance.lending.enums.PaymentStatus;
import com.microfinance.lending.enums.RepaymentFrequency;
import com.microfinance.lending.enums.RestructuringStatus;
import com.microfinance.lending.repository.EmiScheduleRepository;
import com.microfinance.lending.repository.LoanRepository;
import com.microfinance.lending.repository.RestructuringRequestRepository;
import com.microfinance.lending.repository.UserRepository;
import com.microfinance.lending.service.impl.RestructuringServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RestructuringServiceTest {

    @Mock
    private RestructuringRequestRepository restructuringRepository;

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private EmiScheduleRepository emiScheduleRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HolidayService holidayService;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private RestructuringServiceImpl restructuringService;

    private UUID loanId;
    private Loan loan;

    @BeforeEach
    void setUp() {
        loanId = UUID.randomUUID();
        loan = new Loan();
        loan.setLoanId(loanId);
        loan.setLoanNumber("L-555");
        loan.setOutstandingPrincipal(new BigDecimal("10000.00"));
        loan.setInterestRate(new BigDecimal("12.0"));
        loan.setInterestMethod(InterestMethod.FLAT);
        loan.setRepaymentFrequency(RepaymentFrequency.MONTHLY);
    }

    @Test
    void testSubmitHardshipRequest() {
        RestructuringRequestDto dto = new RestructuringRequestDto();
        dto.setLoanId(loanId);
        dto.setHardshipReason("Medical emergency");
        dto.setRevisedTenureMonths(24);

        User officer = new User();
        officer.setUsername("officer1");
        
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(userRepository.findByUsername("officer1")).thenReturn(Optional.of(officer));
        when(restructuringRepository.save(any(RestructuringRequest.class))).thenAnswer(i -> i.getArgument(0));

        RestructuringRequest req = restructuringService.submitRestructuringRequest(dto, "officer1");

        assertEquals(RestructuringStatus.PENDING, req.getStatus());
        assertEquals("Medical emergency", req.getHardshipReason());
        assertEquals(24, req.getRevisedTenureMonths());
        verify(auditService, times(1)).logAction(anyString(), anyString(), anyString(), any(), any(), anyString());
    }

    @Test
    void testApproveRestructuringReplacesFutureEmis() {
        UUID reqId = UUID.randomUUID();
        RestructuringRequest req = new RestructuringRequest();
        req.setRequestId(reqId);
        req.setLoan(loan);
        req.setRevisedTenureMonths(12);
        req.setStatus(RestructuringStatus.PENDING);

        EmiSchedule pastEmi = new EmiSchedule();
        pastEmi.setInstallmentNumber(1);
        pastEmi.setPaymentStatus(PaymentStatus.PAID);
        pastEmi.setPrincipalDue(new BigDecimal("1000"));

        EmiSchedule futureEmi = new EmiSchedule();
        futureEmi.setInstallmentNumber(2);
        futureEmi.setPaymentStatus(PaymentStatus.PENDING);
        futureEmi.setPrincipalDue(new BigDecimal("1000"));

        User manager = new User();
        manager.setUsername("manager1");

        when(restructuringRepository.findById(reqId)).thenReturn(Optional.of(req));
        when(emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loanId))
                .thenReturn(Arrays.asList(pastEmi, futureEmi));
        
        org.mockito.Mockito.lenient().when(userRepository.findByUsername("manager1")).thenReturn(Optional.of(manager));
        org.mockito.Mockito.lenient().when(restructuringRepository.save(any(RestructuringRequest.class))).thenAnswer(i -> i.getArgument(0));
        org.mockito.Mockito.lenient().when(loanRepository.save(any(Loan.class))).thenAnswer(i -> i.getArgument(0));
        org.mockito.Mockito.lenient().when(holidayService.getNextWorkingDay(any(LocalDate.class))).thenAnswer(i -> i.getArgument(0));

        RestructuringRequest approved = restructuringService.approveRestructuring(reqId, "manager1");

        assertEquals(RestructuringStatus.APPROVED, approved.getStatus());
        
        // Verify future EMI is deleted
        verify(emiScheduleRepository, times(1)).delete(argThat(e -> e.getInstallmentNumber() == 2));
        
        // Verify new EMIs are saved
        verify(emiScheduleRepository, times(1)).saveAll(argThat(list -> {
            List<EmiSchedule> newSchedules = (List<EmiSchedule>) list;
            return newSchedules.size() == 12 && newSchedules.get(0).getInstallmentNumber() == 2;
        }));
        
        verify(auditService, times(1)).logAction(anyString(), anyString(), anyString(), any(), any(), anyString());
    }

    @Test
    void testRejectRestructuring() {
        UUID reqId = UUID.randomUUID();
        RestructuringRequest req = new RestructuringRequest();
        req.setRequestId(reqId);
        req.setStatus(RestructuringStatus.PENDING);
        req.setLoan(loan);

        User manager = new User();
        manager.setUsername("manager1");

        when(restructuringRepository.findById(reqId)).thenReturn(Optional.of(req));
        when(userRepository.findByUsername("manager1")).thenReturn(Optional.of(manager));
        when(restructuringRepository.save(any(RestructuringRequest.class))).thenAnswer(i -> i.getArgument(0));

        RestructuringRequest rejected = restructuringService.rejectRestructuring(reqId, "manager1");

        assertEquals(RestructuringStatus.REJECTED, rejected.getStatus());
    }
}
