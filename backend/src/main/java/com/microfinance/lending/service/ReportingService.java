package com.microfinance.lending.service;

import com.microfinance.lending.dto.report.*;
import com.microfinance.lending.enums.ReportFormat;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ReportingService {
    
    DailyPortfolioDto getDailyPortfolio(ReportFilterRequest filter);
    
    MfinDataDto getMfinData(int year, int quarter);
    
    List<RbiPrioritySectorDto> getRbiPrioritySector(ReportFilterRequest filter);
    
    List<LoanOfficerProductivityDto> getLoanOfficerProductivity(ReportFilterRequest filter);
    
    BranchPnlDto getBranchPnl(UUID branchId, int year, int month);
    
    List<SubsidyTrackingDto> getSubsidyTracking(ReportFilterRequest filter);
    
    List<BureauDataDto> getBureauData(int year, int month);
    
    StateRegulatoryDto getStateRegulatory(ReportFilterRequest filter);
    
    ShareholderDto getShareholderReport(ReportFilterRequest filter);
    
    CustomReportDefinitionResponse saveCustomReport(CustomReportDefinitionRequest request);
    
    List<Map<String, Object>> generateCustomReport(UUID reportId);
    
    byte[] exportReport(String reportName, ReportFormat format, List<String> headers, List<Map<String, Object>> data);

    byte[] exportReport(UUID reportId, ReportFormat format);

    DailyReconciliationDto getDailyReconciliation(ReportFilterRequest filter);
}
