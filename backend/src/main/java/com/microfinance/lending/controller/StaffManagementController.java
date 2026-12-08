package com.microfinance.lending.controller;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.service.StaffManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/staff")
public class StaffManagementController {

    private final StaffManagementService staffManagementService;

    public StaffManagementController(StaffManagementService staffManagementService) {
        this.staffManagementService = staffManagementService;
    }

    @PostMapping("/branches")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BranchResponse> createBranch(@RequestBody BranchRequest request) {
        return ResponseEntity.ok(staffManagementService.createBranch(request));
    }

    @PutMapping("/branches/{branchId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BranchResponse> updateBranch(@PathVariable UUID branchId, @RequestBody BranchRequest request) {
        return ResponseEntity.ok(staffManagementService.updateBranch(branchId, request));
    }

    @GetMapping("/branches/all")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'COMPLIANCE')")
    public ResponseEntity<List<BranchResponse>> getAllBranches() {
        return ResponseEntity.ok(staffManagementService.getAllBranches());
    }

    @GetMapping("/branches/{branchId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER', 'COMPLIANCE')")
    public ResponseEntity<BranchResponse> getBranch(@PathVariable UUID branchId) {
        return ResponseEntity.ok(staffManagementService.getBranch(branchId));
    }

    @GetMapping("/branches/{parentId}/hierarchy")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'COMPLIANCE')")
    public ResponseEntity<List<BranchResponse>> getBranchHierarchy(@PathVariable UUID parentId) {
        return ResponseEntity.ok(staffManagementService.getBranchHierarchy(parentId));
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers(
            @RequestParam(required = false) com.microfinance.lending.enums.Role role,
            @RequestParam(required = false) UUID branchId) {
        return ResponseEntity.ok(staffManagementService.getAllUsers(role, branchId));
    }

    @PutMapping("/users/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> updateUser(@PathVariable UUID userId, @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(staffManagementService.updateUser(userId, request));
    }

    @PutMapping("/{userId}/profile")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<LoanOfficerProfileResponse> updateProfile(@PathVariable UUID userId, @RequestBody LoanOfficerProfileRequest request) {
        return ResponseEntity.ok(staffManagementService.createOrUpdateProfile(userId, request));
    }

    @GetMapping("/{userId}/profile")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<LoanOfficerProfileResponse> getProfile(@PathVariable UUID userId) {
        return ResponseEntity.ok(staffManagementService.getProfile(userId));
    }

    @PostMapping("/targets")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<LoanOfficerTargetResponse> createTarget(@RequestBody LoanOfficerTargetRequest request) {
        return ResponseEntity.ok(staffManagementService.createTarget(request));
    }

    @GetMapping("/{userId}/targets")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<List<LoanOfficerTargetResponse>> getTargets(@PathVariable UUID userId) {
        return ResponseEntity.ok(staffManagementService.getOfficerTargets(userId));
    }

    @PostMapping("/transfer-portfolio")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<Void> transferPortfolio(@RequestBody PortfolioTransferRequest request) {
        staffManagementService.transferPortfolio(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{userId}/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<StaffPerformanceDashboardDto> getDashboard(@PathVariable UUID userId) {
        return ResponseEntity.ok(staffManagementService.getDashboard(userId));
    }

    @GetMapping("/{userId}/attrition-risk")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<AttritionRiskResponse> getAttritionRisk(@PathVariable UUID userId) {
        return ResponseEntity.ok(staffManagementService.calculateAttritionRisk(userId));
    }
}
