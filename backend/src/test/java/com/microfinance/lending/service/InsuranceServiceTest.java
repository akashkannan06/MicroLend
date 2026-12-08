package com.microfinance.lending.service;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.ClaimStatus;
import com.microfinance.lending.enums.PolicyStatus;
import com.microfinance.lending.enums.SettlementStatus;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.service.impl.InsuranceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class InsuranceServiceTest {

    @Mock
    private NomineeRepository nomineeRepository;
    @Mock
    private LoanInsurancePolicyRepository policyRepository;
    @Mock
    private InsuranceClaimRepository claimRepository;
    @Mock
    private InsuranceSettlementTransactionRepository settlementRepository;
    @Mock
    private ShgGroupInsuranceRepository shgPolicyRepository;
    @Mock
    private BorrowerRepository borrowerRepository;
    @Mock
    private LoanRepository loanRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private JlgGroupRepository groupRepository;
    @Mock
    private LoanService loanService;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private InsuranceServiceImpl insuranceService;

    private User mockUser;
    private Borrower mockBorrower;
    private Loan mockLoan;
    private LoanProduct mockProduct;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(insuranceService, "gstRate", new BigDecimal("18.00"));

        mockUser = new User();
        mockUser.setId(UUID.randomUUID());
        mockUser.setUsername("testuser");

        mockBorrower = new Borrower();
        mockBorrower.setId(UUID.randomUUID());

        mockProduct = new LoanProduct();
        mockProduct.setInsurancePremiumPct(new BigDecimal("5.00"));

        LoanApplication app = new LoanApplication();
        app.setProduct(mockProduct);

        mockLoan = new Loan();
        mockLoan.setLoanId(UUID.randomUUID());
        mockLoan.setBorrower(mockBorrower);
        mockLoan.setPrincipalAmount(new BigDecimal("10000.00"));
        mockLoan.setDisbursementDate(LocalDate.now());
        mockLoan.setMaturityDate(LocalDate.now().plusMonths(12));
        mockLoan.setApplication(app);
        mockLoan.setLoanNumber("LN-12345");
    }

    @Test
    void testRegisterNominee() {
        NomineeRequest req = new NomineeRequest();
        req.setName("John Doe");
        req.setRelationship("Son");
        req.setDateOfBirth(LocalDate.of(2000, 1, 1));
        req.setContactNumber("9999999999");

        when(borrowerRepository.findById(mockBorrower.getId())).thenReturn(Optional.of(mockBorrower));
        when(nomineeRepository.save(any())).thenAnswer(inv -> {
            Nominee n = inv.getArgument(0);
            n.setNomineeId(UUID.randomUUID());
            return n;
        });

        NomineeResponse res = insuranceService.registerNominee(mockBorrower.getId(), req);

        assertNotNull(res);
        assertEquals("John Doe", res.getName());
        verify(auditService, times(1)).logAction(any(), any(), eq("NOMINEE_REGISTERED"), any(), any(), any());
    }

    @Test
    void testGeneratePolicyForLoan() {
        when(policyRepository.save(any())).thenAnswer(inv -> {
            LoanInsurancePolicy p = inv.getArgument(0);
            p.setPolicyId(UUID.randomUUID());
            return p;
        });

        LoanInsurancePolicy policy = insuranceService.generatePolicyForLoan(mockLoan);

        assertNotNull(policy);
        assertEquals(new BigDecimal("500.00"), policy.getPremiumAmount()); // 5% of 10000
        assertEquals(new BigDecimal("90.00"), policy.getGstAmount()); // 18% of 500
        assertEquals("INS-LN-12345", policy.getCertificateNumber());
        assertEquals(PolicyStatus.ACTIVE, policy.getStatus());
        verify(auditService, times(1)).logAction(any(), any(), eq("POLICY_CREATED"), any(), any(), any());
    }

    @Test
    void testInitiateClaim() {
        ClaimInitiationRequest req = new ClaimInitiationRequest();
        req.setLoanId(mockLoan.getLoanId());
        req.setDeathDate(LocalDate.now());
        req.setClaimAmount(new BigDecimal("10000.00"));
        req.setDocuments(List.of("url1", "url2"));

        when(userRepository.findByUsername(mockUser.getUsername())).thenReturn(Optional.of(mockUser));
        when(loanRepository.findById(mockLoan.getLoanId())).thenReturn(Optional.of(mockLoan));
        when(claimRepository.save(any())).thenAnswer(inv -> {
            InsuranceClaim c = inv.getArgument(0);
            c.setClaimId(UUID.randomUUID());
            return c;
        });

        InsuranceClaimResponse res = insuranceService.initiateClaim(req, mockUser.getUsername());

        assertNotNull(res);
        assertEquals(ClaimStatus.SUBMITTED, res.getStatus());
        assertEquals(2, res.getDocuments().size());
        verify(auditService, times(1)).logAction(any(), any(), eq("CLAIM_INITIATED"), any(), any(), any());
    }

    @Test
    void testSettleClaim() {
        InsuranceClaim mockClaim = new InsuranceClaim();
        mockClaim.setClaimId(UUID.randomUUID());
        mockClaim.setLoan(mockLoan);
        mockClaim.setBorrower(mockBorrower);
        mockClaim.setStatus(ClaimStatus.APPROVED);

        ClaimSettlementRequest req = new ClaimSettlementRequest();
        req.setSettlementAmount(new BigDecimal("9000.00"));
        req.setSettlementDate(LocalDate.now());

        when(userRepository.findByUsername(mockUser.getUsername())).thenReturn(Optional.of(mockUser));
        when(claimRepository.findById(mockClaim.getClaimId())).thenReturn(Optional.of(mockClaim));
        when(claimRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        InsuranceClaimResponse res = insuranceService.settleClaim(mockClaim.getClaimId(), req, mockUser.getUsername());

        assertEquals(ClaimStatus.SETTLED, res.getStatus());
        assertEquals(new BigDecimal("9000.00"), res.getSettlementAmount());
        
        verify(settlementRepository, times(1)).save(any(InsuranceSettlementTransaction.class));
        verify(loanService, times(1)).applyInsuranceSettlement(mockLoan.getLoanId(), new BigDecimal("9000.00"));
        verify(auditService, times(1)).logAction(any(), any(), eq("CLAIM_SETTLED"), any(), any(), any());
    }
}
