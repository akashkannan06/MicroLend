package com.microfinance.lending.config;

import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.*;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.entity.accounting.*;
import com.microfinance.lending.enums.AccountType;
import com.microfinance.lending.repository.accounting.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;
import java.util.Optional;

import java.util.UUID;

import org.springframework.context.annotation.Profile;

@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountRepository accountRepository;
    private final ApplicationContext context;

    public DataInitializer(UserRepository userRepository, BranchRepository branchRepository, PasswordEncoder passwordEncoder, AccountRepository accountRepository, ApplicationContext context) {
        this.userRepository = userRepository;
        this.branchRepository = branchRepository;
        this.passwordEncoder = passwordEncoder;
        this.accountRepository = accountRepository;
        this.context = context;
    }

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Initializing development data...");

        Branch hq = branchRepository.findAll().stream()
                .filter(b -> "HQ".equals(b.getCode()))
                .findFirst()
                .orElseGet(() -> {
                    Branch b = new Branch(UUID.randomUUID(), "Headquarters", "HQ");
                    return branchRepository.save(b);
                });

        Branch downtown = branchRepository.findAll().stream()
                .filter(b -> "DT".equals(b.getCode()))
                .findFirst()
                .orElseGet(() -> {
                    Branch b = new Branch(UUID.randomUUID(), "Downtown Branch", "DT");
                    b.setParentBranch(hq);
                    return branchRepository.save(b);
                });

        User admin = createUserIfNotFound("admin", "admin123", "System Admin", Role.ADMIN, hq);
        createUserIfNotFound("manager", "manager123", "Branch Manager", Role.BRANCH_MANAGER, hq);
        User officer = createUserIfNotFound("officer", "officer123", "Loan Officer", Role.LOAN_OFFICER, downtown);
        createUserIfNotFound("committee", "committee123", "Credit Committee", Role.CREDIT_COMMITTEE, hq);
        createUserIfNotFound("compliance", "compliance123", "Compliance Officer", Role.COMPLIANCE, hq);
        createUserIfNotFound("borrower", "borrower123", "John Borrower", Role.BORROWER, downtown);

        initializeAccounts();
        initializeDemoData(downtown, officer, admin);

        log.info("Development data initialization complete.");
    }

    private void initializeDemoData(Branch branch, User officer, User admin) {
        // 1. Loan Product
        LoanProductRepository productRepo = context.getBean(LoanProductRepository.class);
        LoanProduct product = null;
        if (productRepo.findAll().isEmpty()) {
            product = new LoanProduct();
            product.setProductName("Micro Enterprise Loan");
            product.setProductCode("MEL-01");
            product.setDescription("Standard business loan for micro enterprises");
            product.setInterestRate(BigDecimal.valueOf(18.5));
            product.setMinAmount(BigDecimal.valueOf(10000));
            product.setMaxAmount(BigDecimal.valueOf(50000));
            product.setTenureMonthsOptions(List.of(6, 12, 18, 24));
            product.setInterestMethod(InterestMethod.REDUCING);
            product.setRepaymentFrequency(RepaymentFrequency.MONTHLY);
            product.setProcessingFeePct(BigDecimal.valueOf(2.0));
            product.setInsurancePremiumPct(BigDecimal.valueOf(1.0));
            product.setIsActive(true);
            product = productRepo.save(product);
            log.info("Created Loan Product: {}", product.getProductName());
        } else {
            product = productRepo.findAll().get(0);
        }

        // 2. Village Organisation
        VillageOrganisationRepository voRepo = context.getBean(VillageOrganisationRepository.class);
        VillageOrganisation vo = null;
        if (voRepo.findAll().isEmpty()) {
            vo = new VillageOrganisation();
            vo.setVoName("Sunrise VO");
            vo.setBranch(branch);
            vo.setCreatedAt(LocalDateTime.now());
            vo = voRepo.save(vo);
            log.info("Created VO: {}", vo.getVoName());
        } else {
            vo = voRepo.findAll().get(0);
        }

        // 3. JLG Group
        JlgGroupRepository groupRepo = context.getBean(JlgGroupRepository.class);
        JlgGroup group = null;
        if (groupRepo.findAll().isEmpty()) {
            group = new JlgGroup();
            group.setGroupName("Hope Group");
            group.setGroupType(GroupType.JLG);
            group.setBranch(branch);
            group.setLoanOfficer(officer);
            group.setVo(vo);
            group.setFormationDate(LocalDate.now().minusMonths(1));
            group.setMeetingDay(DayOfWeekEnum.MON);
            group.setMeetingFrequency(MeetingFrequency.WEEKLY);
            group.setIsActive(true);
            group.setGraduationStatus(GraduationStatus.PENDING);
            group = groupRepo.save(group);
            log.info("Created JLG Group: {}", group.getGroupName());
        } else {
            group = groupRepo.findAll().get(0);
        }

        // 4. Borrowers
        BorrowerRepository borrowerRepo = context.getBean(BorrowerRepository.class);
        Borrower b1 = null, b2 = null;
        List<Borrower> borrowers = borrowerRepo.findAll();
        if (borrowers.isEmpty()) {
            b1 = new Borrower();
            b1.setId(UUID.randomUUID());
            b1.setFullName("Raj Kumar");
            b1.setBrn("BRN-001");
            b1.setAadhaarHash("hash1");
            b1.setIncomeMonthly(BigDecimal.valueOf(15000));
            b1.setOccupationType("Trader");
            b1.setGender(Gender.MALE);
            b1.setDateOfBirth(LocalDate.of(1985, 5, 20));
            b1.setMobile("9876543210");
            b1.setAddressVillage("V1");
            b1.setAddressDistrict("D1");
            b1.setAddressState("S1");
            b1.setPincode("123456");
            b1.setKycStatus(KycStatus.VERIFIED);
            b1 = borrowerRepo.save(b1);

            b2 = new Borrower();
            b2.setId(UUID.randomUUID());
            b2.setFullName("Anita Sharma");
            b2.setBrn("BRN-002");
            b2.setAadhaarHash("hash2");
            b2.setIncomeMonthly(BigDecimal.valueOf(12000));
            b2.setOccupationType("Artisan");
            b2.setGender(Gender.FEMALE);
            b2.setDateOfBirth(LocalDate.of(1990, 8, 15));
            b2.setMobile("9876543211");
            b2.setAddressVillage("V1");
            b2.setAddressDistrict("D1");
            b2.setAddressState("S1");
            b2.setPincode("123456");
            b2.setKycStatus(KycStatus.VERIFIED);
            b2 = borrowerRepo.save(b2);
            log.info("Created Borrowers: {} and {}", b1.getFullName(), b2.getFullName());

            JlgMemberRepository memberRepo = context.getBean(JlgMemberRepository.class);
            JlgMember m1 = new JlgMember();
            m1.setBorrower(b1);
            m1.setGroup(group);
            m1.setJoinedDate(LocalDate.now().minusMonths(1));
            m1.setStatus(MembershipStatus.ACTIVE);
            memberRepo.save(m1);

            JlgMember m2 = new JlgMember();
            m2.setBorrower(b2);
            m2.setGroup(group);
            m2.setJoinedDate(LocalDate.now().minusMonths(1));
            m2.setStatus(MembershipStatus.ACTIVE);
            memberRepo.save(m2);
        } else {
            b1 = borrowers.get(0);
            b2 = borrowers.size() > 1 ? borrowers.get(1) : b1;
        }

        // 5. Journal Entry (Capital Injection)
        JournalEntryRepository journalRepo = context.getBean(JournalEntryRepository.class);
        if (journalRepo.findAll().isEmpty()) {
            Account cashAccount = accountRepository.findByAccountCode("1000").orElseThrow();
            
            JournalEntry je = new JournalEntry();
            je.setEntryDate(LocalDate.now());
            je.setReferenceType(ReferenceType.MANUAL);
            je.setReferenceId(UUID.randomUUID());
            je.setDescription("Initial Capital Injection for Demonstrations");

            JournalEntryLine debit = new JournalEntryLine();
            debit.setJournalEntry(je);
            debit.setAccount(cashAccount);
            debit.setDebitAmount(BigDecimal.valueOf(1000000));
            debit.setCreditAmount(BigDecimal.ZERO);

            JournalEntryLine credit = new JournalEntryLine();
            credit.setJournalEntry(je);
            // Create Equity account on the fly if needed, or use a generic one
            Account equityAccount = accountRepository.findByAccountCode("3000").orElseGet(() -> {
                return accountRepository.save(new Account("3000", "Capital / Equity", AccountType.EQUITY));
            });
            credit.setAccount(equityAccount);
            credit.setDebitAmount(BigDecimal.ZERO);
            credit.setCreditAmount(BigDecimal.valueOf(1000000));

            je.setLines(List.of(debit, credit));
            journalRepo.save(je);
            log.info("Injected Capital via Journal Entry.");
        }

        // 6. Loan Applications
        LoanApplicationRepository appRepo = context.getBean(LoanApplicationRepository.class);
        LoanRepository loanRepo = context.getBean(LoanRepository.class);
        if (appRepo.findAll().isEmpty()) {
            // App 1: Disbursed
            LoanApplication app1 = new LoanApplication();
            app1.setApplicationNumber("APP-1001");
            app1.setBorrower(b1);
            app1.setProduct(product);
            app1.setAppliedAmount(BigDecimal.valueOf(25000));
            app1.setTenureMonths(12);
            app1.setPurpose("Inventory Purchase");
            app1.setStatus(ApplicationStatus.DISBURSED);
            app1.setLoanOfficer(officer);
            app1.setBranch(branch);
            app1 = appRepo.save(app1);

            // Create actual loan for App 1 so portfolio dashboards work
            Loan loan1 = new Loan();
            loan1.setApplication(app1);
            loan1.setBorrower(b1);
            loan1.setLoanNumber("LN-1001");
            loan1.setProduct(product);
            loan1.setBranch(branch);
            loan1.setPrincipalAmount(app1.getAppliedAmount());
            loan1.setInterestRate(product.getInterestRate());
            loan1.setInterestMethod(InterestMethod.FLAT);
            loan1.setRepaymentFrequency(RepaymentFrequency.MONTHLY);
            loan1.setTenureMonths(app1.getTenureMonths());
            loan1.setOutstandingPrincipal(app1.getAppliedAmount());
            loan1.setAccruedInterest(BigDecimal.ZERO);
            loan1.setLoanStatus(LoanStatus.ACTIVE);
            loan1.setDisbursementDate(LocalDate.now().minusDays(2));
            loanRepo.save(loan1);

            // App 2: Pending
            LoanApplication app2 = new LoanApplication();
            app2.setApplicationNumber("APP-1002");
            app2.setBorrower(b2);
            app2.setProduct(product);
            app2.setAppliedAmount(BigDecimal.valueOf(30000));
            app2.setTenureMonths(12);
            app2.setPurpose("Equipment Purchase");
            app2.setStatus(ApplicationStatus.SUBMITTED);
            app2.setLoanOfficer(officer);
            app2.setBranch(branch);
            appRepo.save(app2);
            
            log.info("Created Loan Applications and active Loan.");
        }

        // 7. Training Program
        TrainingProgramRepository trainingRepo = context.getBean(TrainingProgramRepository.class);
        if (trainingRepo.findAll().isEmpty()) {
            TrainingProgram program = new TrainingProgram();
            program.setTitle("Advanced Group Collection Techniques");
            program.setDescription("Mandatory training for all loan officers.");
            program.setStartDate(LocalDate.now().minusDays(5));
            program.setEndDate(LocalDate.now().plusDays(5));
            program.setRequiredRole("LOAN_OFFICER");
            trainingRepo.save(program);
            log.info("Created Training Program.");
        }

        // 8. Visit Plan
        VisitPlanRepository visitRepo = context.getBean(VisitPlanRepository.class);
        if (visitRepo.findAll().isEmpty()) {
            VisitPlan plan = new VisitPlan();
            plan.setOfficer(officer);
            plan.setPlannedDate(LocalDate.now());
            plan.setPurpose("Routine Group Collection");
            plan.setGroup(group);
            plan.setStatus(VisitPlanStatus.SCHEDULED);
            visitRepo.save(plan);
            log.info("Created Visit Plan.");
        }
    }

    private void initializeAccounts() {
        createAccountIfNotFound("1000", "Cash / Bank", AccountType.ASSET);
        createAccountIfNotFound("1200", "Loan Portfolio", AccountType.ASSET);
        createAccountIfNotFound("4000", "Interest Income", AccountType.REVENUE);
        createAccountIfNotFound("5000", "Operating Expenses", AccountType.EXPENSE);
    }

    private void createAccountIfNotFound(String code, String name, AccountType type) {
        if (accountRepository.findByAccountCode(code).isEmpty()) {
            accountRepository.save(new Account(code, name, type));
            log.info("Created Account: {} - {}", code, name);
        }
    }

    private User createUserIfNotFound(String username, String password, String name, Role role, Branch branch) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            user = new User();
            user.setId(UUID.randomUUID());
            user.setUsername(username);
            user.setPasswordHash(passwordEncoder.encode(password));
            user.setName(name);
            user.setRole(role);
            user.setActive(true);
            user.setBranch(branch);
            user = userRepository.save(user);
            log.info("Created user: {} with role: {}", username, role.name());
        }
        return user;
    }
}
