package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.StaffManagementService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class StaffManagementServiceImpl implements StaffManagementService {

    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final LoanOfficerProfileRepository profileRepository;
    private final LoanOfficerTargetRepository targetRepository;
    private final LoanApplicationRepository loanApplicationRepository;
    private final JlgGroupRepository jlgGroupRepository;
    private final VisitPlanRepository visitPlanRepository;
    private final FieldVisitRepository fieldVisitRepository;
    private final TrainingAttendanceRepository trainingAttendanceRepository;
    private final AuditService auditService;

    public StaffManagementServiceImpl(BranchRepository branchRepository,
                                      UserRepository userRepository,
                                      LoanOfficerProfileRepository profileRepository,
                                      LoanOfficerTargetRepository targetRepository,
                                      LoanApplicationRepository loanApplicationRepository,
                                      JlgGroupRepository jlgGroupRepository,
                                      VisitPlanRepository visitPlanRepository,
                                      FieldVisitRepository fieldVisitRepository,
                                      TrainingAttendanceRepository trainingAttendanceRepository,
                                      AuditService auditService) {
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.targetRepository = targetRepository;
        this.loanApplicationRepository = loanApplicationRepository;
        this.jlgGroupRepository = jlgGroupRepository;
        this.visitPlanRepository = visitPlanRepository;
        this.fieldVisitRepository = fieldVisitRepository;
        this.trainingAttendanceRepository = trainingAttendanceRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public BranchResponse createBranch(BranchRequest request) {
        Branch branch = new Branch();
        branch.setName(request.getName());
        branch.setCode(request.getCode());
        branch.setBranchType(request.getBranchType());

        if (request.getParentId() != null) {
            Branch parent = branchRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent branch not found"));
            branch.setParentBranch(parent);
        }

        branch = branchRepository.save(branch);
        auditService.logAction("Branch", branch.getId().toString(), "BRANCH_CREATED", null, branch.getName());
        
        return mapToResponse(branch);
    }

    @Override
    @Transactional
    public BranchResponse updateBranch(UUID branchId, BranchRequest request) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new RuntimeException("Branch not found"));
                
        branch.setName(request.getName());
        branch.setCode(request.getCode());
        branch.setBranchType(request.getBranchType());

        if (request.getParentId() != null) {
            if (request.getParentId().equals(branchId)) {
                throw new IllegalArgumentException("Branch cannot be its own parent");
            }
            Branch parent = branchRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent branch not found"));
            branch.setParentBranch(parent);
        } else {
            branch.setParentBranch(null);
        }

        branch = branchRepository.save(branch);
        auditService.logAction("Branch", branch.getId().toString(), "BRANCH_UPDATED", null, branch.getName());
        
        return mapToResponse(branch);
    }

    @Override
    public BranchResponse getBranch(UUID branchId) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new RuntimeException("Branch not found"));
        return mapToResponse(branch);
    }

    @Override
    public List<BranchResponse> getBranchHierarchy(UUID parentId) {
        // Simple 1-level hierarchy for this implementation
        // For deep hierarchy, recursive CTE or multiple queries would be needed
        List<Branch> branches = branchRepository.findAll().stream()
            .filter(b -> b.getParentBranch() != null && b.getParentBranch().getId().equals(parentId))
            .collect(Collectors.toList());
            
        return branches.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<BranchResponse> getAllBranches() {
        return branchRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserResponse> getAllUsers(com.microfinance.lending.enums.Role role, UUID branchId) {
        return userRepository.findAll().stream()
                .filter(u -> role == null || u.getRole() == role)
                .filter(u -> branchId == null || (u.getBranch() != null && u.getBranch().getId().equals(branchId)))
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponse updateUser(UUID userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setName(request.getName());
        user.setMobile(request.getMobile());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());
        user.setActive(request.isActive());

        if (request.getBranchId() != null) {
            Branch branch = branchRepository.findById(request.getBranchId())
                    .orElseThrow(() -> new RuntimeException("Branch not found"));
            user.setBranch(branch);
        } else {
            user.setBranch(null);
        }

        user = userRepository.save(user);

        // Auto-generate profile if role is LOAN_OFFICER and profile doesn't exist
        if (com.microfinance.lending.enums.Role.LOAN_OFFICER == user.getRole()) {
            if (profileRepository.findByOfficer_Id(user.getId()).isEmpty()) {
                LoanOfficerProfile profile = new LoanOfficerProfile();
                profile.setOfficer(user);
                profile.setPerformanceScore(BigDecimal.valueOf(100.0));
                profileRepository.save(profile);
            }
        }

        auditService.logAction("User", user.getId().toString(), "USER_UPDATED", null, user.getUsername());
        return mapToUserResponse(user);
    }

    @Override
    @Transactional
    public LoanOfficerProfileResponse createOrUpdateProfile(UUID officerId, LoanOfficerProfileRequest request) {
        User officer = userRepository.findById(officerId)
                .orElseThrow(() -> new RuntimeException("Officer not found"));

        LoanOfficerProfile profile = profileRepository.findByOfficer_Id(officerId)
                .orElse(new LoanOfficerProfile());
                
        profile.setOfficer(officer);
        profile.setTerritory(request.getTerritory());
        // Default score
        if (profile.getPerformanceScore() == null) {
            profile.setPerformanceScore(BigDecimal.valueOf(100.0));
        }

        profile = profileRepository.save(profile);
        auditService.logAction("LoanOfficerProfile", profile.getProfileId().toString(), "PROFILE_UPDATED", officerId, null, request.getTerritory());
        
        return mapToResponse(profile);
    }

    @Override
    public LoanOfficerProfileResponse getProfile(UUID officerId) {
        LoanOfficerProfile profile = profileRepository.findByOfficer_Id(officerId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
        return mapToResponse(profile);
    }

    @Override
    @Transactional
    public LoanOfficerTargetResponse createTarget(LoanOfficerTargetRequest request) {
        User officer = userRepository.findById(request.getOfficerId())
                .orElseThrow(() -> new RuntimeException("Officer not found"));

        // Check duplicates
        if (targetRepository.findByOfficer_IdAndTargetMonthAndTargetYear(request.getOfficerId(), request.getTargetMonth(), request.getTargetYear()).isPresent()) {
            throw new IllegalArgumentException("Target for this month and year already exists");
        }

        LoanOfficerTarget target = new LoanOfficerTarget();
        target.setOfficer(officer);
        target.setTargetMonth(request.getTargetMonth());
        target.setTargetYear(request.getTargetYear());
        target.setTargetDisbursementAmount(request.getTargetDisbursementAmount());
        target.setTargetLoanCount(request.getTargetLoanCount());
        target.setTargetCollectionEfficiency(request.getTargetCollectionEfficiency());

        target = targetRepository.save(target);
        
        auditService.logAction("LoanOfficerTarget", target.getTargetId().toString(), "TARGET_SET", request.getOfficerId(), null, request.getTargetDisbursementAmount().toString());
        
        return mapToResponse(target);
    }

    @Override
    public List<LoanOfficerTargetResponse> getOfficerTargets(UUID officerId) {
        return targetRepository.findByOfficer_Id(officerId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void transferPortfolio(PortfolioTransferRequest request) {
        if (request.getOldOfficerId().equals(request.getNewOfficerId())) {
            throw new IllegalArgumentException("Cannot transfer to the same officer");
        }

        User oldOfficer = userRepository.findById(request.getOldOfficerId())
                .orElseThrow(() -> new RuntimeException("Old Officer not found"));
        User newOfficer = userRepository.findById(request.getNewOfficerId())
                .orElseThrow(() -> new RuntimeException("New Officer not found"));

        if (!"LOAN_OFFICER".equals(newOfficer.getRole().name())) {
            throw new IllegalArgumentException("Target user is not a loan officer");
        }
        if (!newOfficer.isActive()) {
            throw new IllegalArgumentException("Target officer is inactive");
        }

        // Transfer LoanApplications
        List<LoanApplication> applications = loanApplicationRepository.findAll().stream()
                .filter(app -> app.getLoanOfficer() != null && app.getLoanOfficer().getId().equals(oldOfficer.getId()))
                .filter(app -> app.getStatus() != com.microfinance.lending.enums.ApplicationStatus.REJECTED)
                .collect(Collectors.toList());
                
        for (LoanApplication app : applications) {
            app.setLoanOfficer(newOfficer);
            loanApplicationRepository.save(app);
        }

        // Transfer Groups
        List<JlgGroup> groups = jlgGroupRepository.findAll().stream()
                .filter(g -> g.getLoanOfficer() != null && g.getLoanOfficer().getId().equals(oldOfficer.getId()))
                .collect(Collectors.toList());
                
        for (JlgGroup group : groups) {
            group.setLoanOfficer(newOfficer);
            jlgGroupRepository.save(group);
        }

        auditService.logAction("Portfolio", oldOfficer.getId().toString(), "PORTFOLIO_TRANSFERRED", null, newOfficer.getId().toString());
    }

    @Override
    public StaffPerformanceDashboardDto getDashboard(UUID officerId) {
        // Simplified simulated metrics for dashboard
        StaffPerformanceDashboardDto dto = new StaffPerformanceDashboardDto();
        
        long activeLoanCount = loanApplicationRepository.findAll().stream()
                .filter(app -> app.getLoanOfficer() != null && app.getLoanOfficer().getId().equals(officerId))
                .filter(app -> app.getStatus() == com.microfinance.lending.enums.ApplicationStatus.APPROVED || 
                               app.getStatus() == com.microfinance.lending.enums.ApplicationStatus.DISBURSED)
                .count();
                
        dto.setActiveLoanCount((int) activeLoanCount);
        dto.setActiveAum(BigDecimal.valueOf(activeLoanCount * 10000)); // Simulated AUM
        dto.setCurrentMonthCollectionEfficiency(BigDecimal.valueOf(98.5));
        dto.setCurrentMonthDisbursement(BigDecimal.valueOf(50000));
        dto.setCurrentMonthLoanCount(5);
        dto.setTargetAchievementPercentage(BigDecimal.valueOf(100.0));
        dto.setRecentPerformanceTrend("STABLE");
        
        return dto;
    }

    @Override
    public AttritionRiskResponse calculateAttritionRisk(UUID officerId) {
        BigDecimal score = BigDecimal.ZERO;
        StringBuilder breakdown = new StringBuilder();

        // 1. Target Achievement (30%)
        // Placeholder for actual calculation, adding full 30 for demonstration
        score = score.add(BigDecimal.valueOf(30));
        breakdown.append("Target Achievement: 30/30 (Assumed 100%). ");

        // 2. Collection Efficiency (30%)
        // Placeholder, adding full 30
        score = score.add(BigDecimal.valueOf(30));
        breakdown.append("Collection Efficiency: 30/30 (Assumed 100%). ");

        // 3. Field Visit Activity (20%)
        List<VisitPlan> plans = visitPlanRepository.findByOfficer_Id(officerId);
        long executedCount = fieldVisitRepository.findAll().stream()
                .filter(v -> v.getOfficer() != null && v.getOfficer().getId().equals(officerId))
                .count();
        
        BigDecimal visitScore = BigDecimal.valueOf(20);
        if (!plans.isEmpty()) {
            double ratio = (double) executedCount / plans.size();
            if (ratio < 1.0) {
                visitScore = BigDecimal.valueOf(20 * ratio).setScale(2, RoundingMode.HALF_UP);
            }
        }
        score = score.add(visitScore);
        breakdown.append("Field Visit Activity: ").append(visitScore).append("/20. ");

        // 4. Training Completion (10%)
        long failedTraining = trainingAttendanceRepository.findByOfficer_Id(officerId).stream()
                .filter(a -> a.getStatus() == com.microfinance.lending.enums.TrainingStatus.FAILED)
                .count();
        BigDecimal trainingScore = failedTraining > 0 ? BigDecimal.ZERO : BigDecimal.valueOf(10);
        score = score.add(trainingScore);
        breakdown.append("Training Completion: ").append(trainingScore).append("/10. ");

        // 5. Recent Performance Trend (10%)
        // Placeholder
        score = score.add(BigDecimal.valueOf(10));
        breakdown.append("Recent Performance Trend: 10/10 (Assumed STABLE).");

        // Ensure score bounds
        if (score.compareTo(BigDecimal.ZERO) < 0) score = BigDecimal.ZERO;
        if (score.compareTo(BigDecimal.valueOf(100)) > 0) score = BigDecimal.valueOf(100);

        AttritionRiskResponse response = new AttritionRiskResponse();
        response.setRiskScore(score);
        
        if (score.compareTo(BigDecimal.valueOf(80)) >= 0) {
            response.setRiskBand("LOW");
        } else if (score.compareTo(BigDecimal.valueOf(50)) >= 0) {
            response.setRiskBand("MEDIUM");
        } else {
            response.setRiskBand("HIGH");
        }
        
        response.setBreakdown(breakdown.toString());
        
        return response;
    }

    private BranchResponse mapToResponse(Branch branch) {
        BranchResponse response = new BranchResponse();
        response.setId(branch.getId());
        response.setName(branch.getName());
        response.setCode(branch.getCode());
        response.setBranchType(branch.getBranchType());
        if (branch.getParentBranch() != null) {
            response.setParentId(branch.getParentBranch().getId());
        }
        return response;
    }

    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setName(user.getName());
        response.setMobile(user.getMobile());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setActive(user.isActive());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());
        if (user.getBranch() != null) {
            response.setBranchId(user.getBranch().getId());
            response.setBranchName(user.getBranch().getName());
        }
        return response;
    }

    private LoanOfficerProfileResponse mapToResponse(LoanOfficerProfile profile) {
        LoanOfficerProfileResponse response = new LoanOfficerProfileResponse();
        response.setProfileId(profile.getProfileId());
        response.setUserId(profile.getOfficer().getId());
        response.setUsername(profile.getOfficer().getUsername());
        response.setTerritory(profile.getTerritory());
        response.setPerformanceScore(profile.getPerformanceScore());
        
        // active loan count calculated dynamically
        long count = loanApplicationRepository.findAll().stream()
                .filter(app -> app.getLoanOfficer() != null && app.getLoanOfficer().getId().equals(profile.getOfficer().getId()))
                .filter(app -> app.getStatus() == com.microfinance.lending.enums.ApplicationStatus.DISBURSED)
                .count();
        response.setActiveLoanCount((int) count);
        
        return response;
    }

    private LoanOfficerTargetResponse mapToResponse(LoanOfficerTarget target) {
        LoanOfficerTargetResponse response = new LoanOfficerTargetResponse();
        response.setTargetId(target.getTargetId());
        response.setOfficerId(target.getOfficer().getId());
        response.setTargetMonth(target.getTargetMonth());
        response.setTargetYear(target.getTargetYear());
        response.setTargetDisbursementAmount(target.getTargetDisbursementAmount());
        response.setTargetLoanCount(target.getTargetLoanCount());
        response.setTargetCollectionEfficiency(target.getTargetCollectionEfficiency());
        return response;
    }
}
