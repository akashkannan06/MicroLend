package com.microfinance.lending.service;

import com.microfinance.lending.dto.VillageOrganisationRequest;
import com.microfinance.lending.dto.VillageOrganisationResponse;
import com.microfinance.lending.entity.VillageOrganisation;

import java.util.List;
import java.util.UUID;

public interface VillageOrganisationService {
    VillageOrganisation createVo(VillageOrganisationRequest request);
    VillageOrganisation linkShgToVo(UUID voId, UUID shgId);
    List<VillageOrganisationResponse> getAllVos();
}
