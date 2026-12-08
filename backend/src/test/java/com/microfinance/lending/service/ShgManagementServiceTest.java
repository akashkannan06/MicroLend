package com.microfinance.lending.service;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.GroupType;
import com.microfinance.lending.enums.LoanStatus;
import com.microfinance.lending.enums.ShgGrade;
import com.microfinance.lending.enums.TransactionType;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.service.impl.ShgManagementServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShgManagementServiceTest {

    @Mock private JlgGroupRepository groupRepository;
    @Mock private BorrowerRepository borrowerRepository;
    @Mock private UserRepository userRepository;
    @Mock private ShgSavingsRepository savingsRepository;
    @Mock private ShgInternalLoanRepository internalLoanRepository;
    @Mock private ShgMeetingRepository meetingRepository;
    @Mock private ShgProfitDistributionRepository profitRepository;
    @Mock private ShgCapacityBuildingRepository trainingRepository;
    @Mock private AuditService auditService;
    @Mock private LoanRepository loanRepository;

    @InjectMocks
    private ShgManagementServiceImpl shgService;

    private UUID groupId = UUID.randomUUID();
    private UUID borrowerId = UUID.randomUUID();
    private JlgGroup shg;
    private Borrower borrower;
    private User user;

    @BeforeEach
    void setUp() {
        shg = new JlgGroup();
        shg.setGroupId(groupId);
        shg.setGroupType(GroupType.SHG);
        
        borrower = new Borrower();
        borrower.setId(borrowerId);
        
        user = new User();
        user.setUsername("loanofficer");
    }

    @Test
    void testRecordSavings_Initial() {
        ShgSavingsRequest req = new ShgSavingsRequest();
        req.setGroupId(groupId);
        req.setBorrowerId(borrowerId);
        req.setAmount(new BigDecimal("500.00"));

        when(groupRepository.findById(groupId)).thenReturn(Optional.of(shg));
        when(borrowerRepository.findById(borrowerId)).thenReturn(Optional.of(borrower));
        when(userRepository.findByUsername("loanofficer")).thenReturn(Optional.of(user));
        when(savingsRepository.findByBorrower_IdOrderByTransactionDateAsc(borrowerId)).thenReturn(Collections.emptyList());
        
        when(savingsRepository.save(any(ShgSavings.class))).thenAnswer(i -> {
            ShgSavings s = i.getArgument(0);
            s.setSavingsId(UUID.randomUUID());
            return s;
        });

        ShgSavings savings = shgService.recordSavings(req, "loanofficer");
        
        assertEquals(new BigDecimal("500.00"), savings.getAmount());
        assertEquals(new BigDecimal("500.00"), savings.getRunningBalance());
        verify(auditService, times(1)).logAction(any(), any(), any(), any(), any(), any());
    }

    @Test
    void testCalculateCorpus() {
        when(groupRepository.findById(groupId)).thenReturn(Optional.of(shg));

        ShgSavings s1 = new ShgSavings();
        s1.setAmount(new BigDecimal("1000.00"));
        s1.setTransactionType(TransactionType.CREDIT);
        
        ShgInternalLoan il = new ShgInternalLoan();
        il.setPrincipal(new BigDecimal("200.00"));

        Loan mfiLoan = new Loan();
        mfiLoan.setOutstandingPrincipal(new BigDecimal("5000.00"));
        mfiLoan.setLoanStatus(LoanStatus.ACTIVE);

        when(savingsRepository.findByGroup_GroupId(groupId)).thenReturn(Arrays.asList(s1));
        when(internalLoanRepository.findByGroup_GroupIdAndStatus(groupId, LoanStatus.ACTIVE)).thenReturn(Arrays.asList(il));
        when(loanRepository.findByBorrower_Id(eq(groupId), any())).thenReturn(new org.springframework.data.domain.PageImpl<>(Arrays.asList(mfiLoan)));

        BigDecimal corpus = shgService.calculateCorpus(groupId);
        // 1000 - 200 + 5000 = 5800
        assertEquals(new BigDecimal("5800.00"), corpus);
    }

    @Test
    void testGradeShg_GradeA() {
        when(groupRepository.findById(groupId)).thenReturn(Optional.of(shg));

        ShgMeeting m = new ShgMeeting();
        m.setAttendanceCount(10); // 6 meetings of 10 = 60/60 = 100%
        
        when(meetingRepository.findByGroup_GroupIdOrderByMeetingDateDesc(groupId))
            .thenReturn(Arrays.asList(m, m, m, m, m, m));

        ShgGrade grade = shgService.gradeShg(groupId);
        assertEquals(ShgGrade.A, grade);
    }
}
