package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.GroupType;
import com.microfinance.lending.enums.LoanStatus;
import com.microfinance.lending.enums.ShgGrade;
import com.microfinance.lending.enums.TransactionType;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.ShgManagementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ShgManagementServiceImpl implements ShgManagementService {

    @Autowired
    private JlgGroupRepository groupRepository;
    @Autowired
    private BorrowerRepository borrowerRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ShgSavingsRepository savingsRepository;
    @Autowired
    private ShgInternalLoanRepository internalLoanRepository;
    @Autowired
    private ShgMeetingRepository meetingRepository;
    @Autowired
    private ShgProfitDistributionRepository profitRepository;
    @Autowired
    private ShgCapacityBuildingRepository trainingRepository;
    @Autowired
    private AuditService auditService;
    @Autowired
    private LoanRepository loanRepository;

    private JlgGroup getValidShg(UUID groupId) {
        JlgGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        if (group.getGroupType() != GroupType.SHG) {
            throw new IllegalArgumentException("Operation only supported for SHGs");
        }
        return group;
    }

    @Override
    @Transactional
    public JlgGroup linkBankAccount(UUID groupId, String bankAccountNumber, String ifscCode) {
        JlgGroup group = getValidShg(groupId);
        group.setBankAccountNumber(bankAccountNumber);
        group.setIfscCode(ifscCode);
        return groupRepository.save(group);
    }

    @Override
    @Transactional
    public ShgSavings recordSavings(ShgSavingsRequest request, String username) {
        JlgGroup group = getValidShg(request.getGroupId());
        Borrower borrower = borrowerRepository.findById(request.getBorrowerId())
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<ShgSavings> previous = savingsRepository.findByBorrower_IdOrderByTransactionDateAsc(borrower.getId());
        BigDecimal runningBalance = previous.isEmpty() ? BigDecimal.ZERO : previous.get(previous.size() - 1).getRunningBalance();
        runningBalance = runningBalance.add(request.getAmount());

        ShgSavings savings = new ShgSavings();
        savings.setGroup(group);
        savings.setBorrower(borrower);
        savings.setAmount(request.getAmount());
        savings.setTransactionType(TransactionType.CREDIT);
        savings.setTransactionDate(LocalDate.now());
        savings.setRunningBalance(runningBalance);
        savings.setRecordedBy(user);
        
        savings = savingsRepository.save(savings);

        auditService.logAction("SHG_SAVINGS_RECORDED", savings.getSavingsId().toString(), "Savings collected", user.getId(), "{}", "Amt: " + request.getAmount());
        return savings;
    }

    @Override
    public List<ShgSavingsPassbookResponse> getPassbook(UUID borrowerId) {
        return savingsRepository.findByBorrower_IdOrderByTransactionDateAsc(borrowerId).stream()
                .map(s -> new ShgSavingsPassbookResponse(
                        s.getTransactionDate(),
                        s.getTransactionType(),
                        s.getAmount(),
                        s.getRunningBalance(),
                        s.getRecordedBy().getUsername()))
                .collect(Collectors.toList());
    }

    @Override
    public BigDecimal calculateCorpus(UUID groupId) {
        getValidShg(groupId);

        // SHG corpus calculation: total savings + interest + MFI linkage loan outstanding
        BigDecimal totalSavings = savingsRepository.findByGroup_GroupId(groupId).stream()
                .filter(s -> s.getTransactionType() == TransactionType.CREDIT)
                .map(ShgSavings::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Subtract internal loan funded
        BigDecimal internalLoans = internalLoanRepository.findByGroup_GroupIdAndStatus(groupId, LoanStatus.ACTIVE).stream()
                .map(ShgInternalLoan::getPrincipal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // MFI linkage loan outstanding - query from standard loans where borrower is actually the group?
        // SRS says "bank linkage loan application for SHGs based on corpus multiple". 
        BigDecimal mfiLoansOutstanding = loanRepository.findByBorrower_Id(groupId, org.springframework.data.domain.Pageable.unpaged()).getContent().stream() // If SHG is borrower
                .filter(l -> l.getLoanStatus() == LoanStatus.ACTIVE)
                .map(Loan::getOutstandingPrincipal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalSavings.subtract(internalLoans).add(mfiLoansOutstanding);
    }

    @Override
    @Transactional
    public ShgInternalLoan issueInternalLoan(ShgInternalLoanRequest request) {
        JlgGroup group = getValidShg(request.getGroupId());
        Borrower borrower = borrowerRepository.findById(request.getBorrowerId())
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));

        BigDecimal currentCorpus = calculateCorpus(request.getGroupId());
        if (currentCorpus.compareTo(request.getPrincipal()) < 0) {
            throw new IllegalArgumentException("Requested loan exceeds SHG corpus limit");
        }

        ShgInternalLoan loan = new ShgInternalLoan();
        loan.setGroup(group);
        loan.setBorrower(borrower);
        loan.setPrincipal(request.getPrincipal());
        loan.setInterestRate(request.getInterestRate());
        loan.setTenureMonths(request.getTenureMonths());
        loan.setOutstandingBalance(request.getPrincipal());
        loan.setStatus(LoanStatus.ACTIVE);
        loan.setIssuedDate(LocalDate.now());

        loan = internalLoanRepository.save(loan);
        auditService.logAction("SHG_INTERNAL_LOAN_ISSUED", loan.getInternalLoanId().toString(), "Internal loan", null, "{}", "Amt: " + loan.getPrincipal());
        return loan;
    }

    @Override
    @Transactional
    public ShgInternalLoan recordInternalLoanRepayment(UUID internalLoanId, BigDecimal amount) {
        ShgInternalLoan loan = internalLoanRepository.findById(internalLoanId)
                .orElseThrow(() -> new ResourceNotFoundException("Internal loan not found"));
        
        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new IllegalArgumentException("Loan is not active");
        }

        BigDecimal newBalance = loan.getOutstandingBalance().subtract(amount);
        if (newBalance.compareTo(BigDecimal.ZERO) <= 0) {
            loan.setOutstandingBalance(BigDecimal.ZERO);
            loan.setStatus(LoanStatus.CLOSED);
        } else {
            loan.setOutstandingBalance(newBalance);
        }

        loan = internalLoanRepository.save(loan);
        auditService.logAction("SHG_INTERNAL_LOAN_REPAYMENT", loan.getInternalLoanId().toString(), "Repayment", null, "{}", "Amt: " + amount);
        return loan;
    }

    @Override
    @Transactional
    public ShgMeeting recordMeeting(ShgMeetingRequest request) {
        JlgGroup group = getValidShg(request.getGroupId());
        
        ShgMeeting meeting = new ShgMeeting();
        meeting.setGroup(group);
        meeting.setMeetingDate(request.getMeetingDate());
        meeting.setAttendanceCount(request.getAttendanceCount());
        meeting.setAgenda(request.getAgenda());
        meeting.setDiscussionMinutes(request.getDiscussionMinutes());
        meeting.setSavingsCollected(request.getSavingsCollected());
        
        meeting = meetingRepository.save(meeting);
        auditService.logAction("SHG_MEETING_RECORDED", meeting.getMeetingId().toString(), "Meeting recorded", null, "{}", "Attendance: " + request.getAttendanceCount());
        return meeting;
    }

    @Override
    @Transactional
    public ShgGrade gradeShg(UUID groupId) {
        JlgGroup group = getValidShg(groupId);
        List<ShgMeeting> meetings = meetingRepository.findByGroup_GroupIdOrderByMeetingDateDesc(groupId);
        
        if (meetings.size() < 6) {
            group.setShgGrade(ShgGrade.UNGRADED); // Not enough history
        } else {
            // Simplified grading algorithm based on SRS:
            // > 90% attendance -> Grade A
            // > 70% attendance -> Grade B
            // else Grade C
            long totalAttendance = meetings.stream().limit(6).mapToInt(ShgMeeting::getAttendanceCount).sum();
            // Assuming average group size is 10 for logic
            long expected = 60; 
            double ratio = (double) totalAttendance / expected;
            if (ratio >= 0.9) group.setShgGrade(ShgGrade.A);
            else if (ratio >= 0.7) group.setShgGrade(ShgGrade.B);
            else group.setShgGrade(ShgGrade.C);
        }

        groupRepository.save(group);
        auditService.logAction("SHG_GRADED", group.getGroupId().toString(), "SHG graded: " + group.getShgGrade(), null, "{}", "");
        return group.getShgGrade();
    }

    @Override
    @Transactional
    public ShgProfitDistribution distributeProfit(UUID groupId, int year) {
        JlgGroup group = getValidShg(groupId);
        // Calculate mock profit from internal loans
        BigDecimal profit = internalLoanRepository.findByGroup_GroupId(groupId).stream()
                .filter(l -> l.getIssuedDate().getYear() == year)
                .map(l -> l.getPrincipal().multiply(l.getInterestRate()).divide(new BigDecimal(100)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        ShgProfitDistribution pd = new ShgProfitDistribution();
        pd.setGroup(group);
        pd.setDistributionYear(year);
        pd.setTotalProfit(profit);
        pd.setDistributedAmount(profit); // All profit distributed
        pd.setDistributedDate(LocalDate.now());
        
        return profitRepository.save(pd);
    }

    @Override
    @Transactional
    public ShgCapacityBuilding recordCapacityBuilding(ShgCapacityBuildingRequest request) {
        JlgGroup group = getValidShg(request.getGroupId());
        
        ShgCapacityBuilding training = new ShgCapacityBuilding();
        training.setGroup(group);
        training.setTrainingTopic(request.getTrainingTopic());
        training.setTrainingDate(request.getTrainingDate());
        training.setAttendeesCount(request.getAttendeesCount());
        training.setIsSkillDevelopment(request.getIsSkillDevelopment());
        training.setIsLivelihoodActivity(request.getIsLivelihoodActivity());
        
        return trainingRepository.save(training);
    }
}
