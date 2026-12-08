package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.VillageOrganisationRequest;
import com.microfinance.lending.dto.VillageOrganisationResponse;
import com.microfinance.lending.entity.Branch;
import com.microfinance.lending.entity.JlgGroup;
import com.microfinance.lending.entity.VillageOrganisation;
import com.microfinance.lending.enums.GroupType;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.repository.BranchRepository;
import com.microfinance.lending.repository.JlgGroupRepository;
import com.microfinance.lending.repository.VillageOrganisationRepository;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.VillageOrganisationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class VillageOrganisationServiceImpl implements VillageOrganisationService {

    @Autowired
    private VillageOrganisationRepository voRepository;

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private JlgGroupRepository jlgGroupRepository;

    @Autowired
    private AuditService auditService;

    @Override
    @Transactional
    public VillageOrganisation createVo(VillageOrganisationRequest request) {
        Branch branch = branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));

        VillageOrganisation vo = new VillageOrganisation();
        vo.setVoName(request.getVoName());
        vo.setBranch(branch);

        return voRepository.save(vo);
    }

    @Override
    @Transactional
    public VillageOrganisation linkShgToVo(UUID voId, UUID shgId) {
        VillageOrganisation vo = voRepository.findById(voId)
                .orElseThrow(() -> new ResourceNotFoundException("VO not found"));
        
        JlgGroup shg = jlgGroupRepository.findById(shgId)
                .orElseThrow(() -> new ResourceNotFoundException("SHG not found"));

        if (shg.getGroupType() != GroupType.SHG) {
            throw new IllegalArgumentException("Only SHG groups can be linked to a VO");
        }

        // Business Rule: 10-20 SHGs per VO
        int currentCount = vo.getShgs() != null ? vo.getShgs().size() : 0;
        if (currentCount >= 20) {
            throw new IllegalArgumentException("VO cannot exceed 20 SHGs");
        }

        shg.setVo(vo);
        jlgGroupRepository.save(shg);

        auditService.logAction("VO_LINKED", shg.getGroupId().toString(), "Linked to VO: " + vo.getVoName(),
                null, "{}", "SHG linked to VO");

        return vo;
    }

    @Override
    public List<VillageOrganisationResponse> getAllVos() {
        return voRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    private VillageOrganisationResponse mapToResponse(VillageOrganisation vo) {
        VillageOrganisationResponse response = new VillageOrganisationResponse();
        response.setVoId(vo.getVoId());
        response.setVoName(vo.getVoName());
        response.setBranchId(vo.getBranch().getId());
        response.setBranchName(vo.getBranch().getName());
        response.setShgCount(vo.getShgs() != null ? vo.getShgs().size() : 0);
        response.setCreatedAt(vo.getCreatedAt());
        return response;
    }
}
