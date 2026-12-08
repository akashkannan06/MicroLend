package com.microfinance.lending.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class LoanOfficerProfileRequest {
    private String territory;

    public String getTerritory() { return territory; }
    public void setTerritory(String territory) { this.territory = territory; }
}
