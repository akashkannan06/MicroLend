package com.microfinance.lending.controller;

import com.microfinance.lending.dto.VillageOrganisationRequest;
import com.microfinance.lending.dto.VillageOrganisationResponse;
import com.microfinance.lending.entity.VillageOrganisation;
import com.microfinance.lending.service.VillageOrganisationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vo")
public class VillageOrganisationController {

    @Autowired
    private VillageOrganisationService voService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<VillageOrganisation> createVo(@RequestBody VillageOrganisationRequest request) {
        return ResponseEntity.ok(voService.createVo(request));
    }

    @PostMapping("/{voId}/shgs/{shgId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER')")
    public ResponseEntity<VillageOrganisation> linkShgToVo(@PathVariable UUID voId, @PathVariable UUID shgId) {
        return ResponseEntity.ok(voService.linkShgToVo(voId, shgId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<List<VillageOrganisationResponse>> getAllVos() {
        return ResponseEntity.ok(voService.getAllVos());
    }
}
