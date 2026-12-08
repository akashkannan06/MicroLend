package com.microfinance.lending.service;

import com.microfinance.lending.dto.*;

import java.util.List;
import java.util.UUID;

public interface StaffManagementService {
    BranchResponse createBranch(BranchRequest request);
    BranchResponse updateBranch(UUID branchId, BranchRequest request);
    BranchResponse getBranch(UUID branchId);
    List<BranchResponse> getBranchHierarchy(UUID parentId);
    List<BranchResponse> getAllBranches();

    List<UserResponse> getAllUsers(com.microfinance.lending.enums.Role role, UUID branchId);
    UserResponse updateUser(UUID userId, UserUpdateRequest request);

    LoanOfficerProfileResponse createOrUpdateProfile(UUID officerId, LoanOfficerProfileRequest request);
    LoanOfficerProfileResponse getProfile(UUID officerId);

    LoanOfficerTargetResponse createTarget(LoanOfficerTargetRequest request);
    List<LoanOfficerTargetResponse> getOfficerTargets(UUID officerId);

    void transferPortfolio(PortfolioTransferRequest request);

    StaffPerformanceDashboardDto getDashboard(UUID officerId);
    AttritionRiskResponse calculateAttritionRisk(UUID officerId);
}
