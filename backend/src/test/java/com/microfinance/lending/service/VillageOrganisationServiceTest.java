package com.microfinance.lending.service;

import com.microfinance.lending.dto.VillageOrganisationRequest;
import com.microfinance.lending.entity.Branch;
import com.microfinance.lending.entity.JlgGroup;
import com.microfinance.lending.entity.VillageOrganisation;
import com.microfinance.lending.enums.GroupType;
import com.microfinance.lending.repository.BranchRepository;
import com.microfinance.lending.repository.JlgGroupRepository;
import com.microfinance.lending.repository.VillageOrganisationRepository;
import com.microfinance.lending.service.impl.VillageOrganisationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VillageOrganisationServiceTest {

    @Mock
    private VillageOrganisationRepository voRepository;

    @Mock
    private BranchRepository branchRepository;

    @Mock
    private JlgGroupRepository jlgGroupRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private VillageOrganisationServiceImpl voService;

    private UUID branchId = UUID.randomUUID();
    private UUID voId = UUID.randomUUID();
    private UUID shgId = UUID.randomUUID();

    @Test
    void testCreateVo() {
        VillageOrganisationRequest req = new VillageOrganisationRequest();
        req.setVoName("Test VO");
        req.setBranchId(branchId);

        when(branchRepository.findById(branchId)).thenReturn(Optional.of(new Branch()));
        when(voRepository.save(any(VillageOrganisation.class))).thenAnswer(i -> i.getArgument(0));

        VillageOrganisation vo = voService.createVo(req);
        assertEquals("Test VO", vo.getVoName());
    }

    @Test
    void testLinkShgToVo_Success() {
        VillageOrganisation vo = new VillageOrganisation();
        vo.setShgs(new ArrayList<>());
        
        JlgGroup shg = new JlgGroup();
        shg.setGroupId(shgId);
        shg.setGroupType(GroupType.SHG);

        when(voRepository.findById(voId)).thenReturn(Optional.of(vo));
        when(jlgGroupRepository.findById(shgId)).thenReturn(Optional.of(shg));

        voService.linkShgToVo(voId, shgId);

        verify(jlgGroupRepository, times(1)).save(shg);
        assertEquals(vo, shg.getVo());
    }

    @Test
    void testLinkShgToVo_RejectsJlg() {
        VillageOrganisation vo = new VillageOrganisation();
        JlgGroup shg = new JlgGroup();
        shg.setGroupType(GroupType.JLG);

        when(voRepository.findById(voId)).thenReturn(Optional.of(vo));
        when(jlgGroupRepository.findById(shgId)).thenReturn(Optional.of(shg));

        assertThrows(IllegalArgumentException.class, () -> {
            voService.linkShgToVo(voId, shgId);
        });
    }
}
