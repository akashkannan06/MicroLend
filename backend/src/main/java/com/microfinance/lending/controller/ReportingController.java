package com.microfinance.lending.controller;

import com.microfinance.lending.dto.report.*;
import com.microfinance.lending.enums.ReportFormat;
import com.microfinance.lending.service.ReportingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")

public class ReportingController {

    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @PostMapping("/custom/{reportId}/export")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'REGIONAL_MANAGER', 'ADMIN', 'COMPLIANCE')")
    public ResponseEntity<byte[]> exportCustomReport(@PathVariable UUID reportId, @RequestParam ReportFormat format) {
        byte[] fileBytes = reportingService.exportReport(reportId, format);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"custom_report." + format.name().toLowerCase() + "\"")
                .contentType(getMediaTypeForFormat(format))
                .body(fileBytes);
    }
    
    @PostMapping("/daily-reconciliation")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER', 'ADMIN', 'COMPLIANCE')")
    public ResponseEntity<DailyReconciliationDto> getDailyReconciliation(@RequestBody ReportFilterRequest filter) {
        return ResponseEntity.ok(reportingService.getDailyReconciliation(filter));
    }
    
    private MediaType getMediaTypeForFormat(ReportFormat format) {
        return switch (format) {
            case PDF -> MediaType.APPLICATION_PDF;
            case EXCEL -> MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            case CSV -> MediaType.parseMediaType("text/csv");
            default -> throw new IllegalArgumentException("Unsupported format: " + format);
        };
    }

    @GetMapping("/daily-portfolio")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER')")
    public ResponseEntity<DailyPortfolioDto> getDailyPortfolio(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) UUID branchId,
            @RequestParam(required = false) UUID productId) {
        
        ReportFilterRequest filter = new ReportFilterRequest();
        filter.setStartDate(startDate);
        filter.setEndDate(endDate);
        filter.setBranchId(branchId);
        filter.setProductId(productId);
        
        return ResponseEntity.ok(reportingService.getDailyPortfolio(filter));
    }

    @GetMapping(value = "/mfin", produces = "text/csv")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE')")
    public ResponseEntity<byte[]> getMfinData(
            @RequestParam int year,
            @RequestParam int quarter) {
        
        MfinDataDto data = reportingService.getMfinData(year, quarter);
        
        List<String> headers = List.of("Quarter", "Year", "Active Clients", "Gross Loan Portfolio", "Disbursements During Quarter");
        List<Map<String, Object>> rows = List.of(Map.of(
            "Quarter", data.getQuarter(),
            "Year", data.getYear(),
            "Active Clients", data.getActiveClients(),
            "Gross Loan Portfolio", data.getGrossLoanPortfolio(),
            "Disbursements During Quarter", data.getDisbursementsDuringQuarter()
        ));
        
        byte[] csv = reportingService.exportReport("MFIN Report", ReportFormat.CSV, headers, rows);
        
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.parseMediaType("text/csv"));
        httpHeaders.setContentDispositionFormData("attachment", "mfin_data.csv");
        
        return new ResponseEntity<>(csv, httpHeaders, HttpStatus.OK);
    }

    @GetMapping("/rbi-priority-sector")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE')")
    public ResponseEntity<List<RbiPrioritySectorDto>> getRbiPrioritySector(
            @RequestParam(required = false) UUID branchId) {
        
        ReportFilterRequest filter = new ReportFilterRequest();
        filter.setBranchId(branchId);
        
        return ResponseEntity.ok(reportingService.getRbiPrioritySector(filter));
    }

    @GetMapping("/loan-officer-productivity")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<List<LoanOfficerProductivityDto>> getLoanOfficerProductivity(
            @RequestParam(required = false) UUID branchId) {
        
        ReportFilterRequest filter = new ReportFilterRequest();
        filter.setBranchId(branchId);
        
        return ResponseEntity.ok(reportingService.getLoanOfficerProductivity(filter));
    }

    @GetMapping("/branch-pnl")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER')")
    public ResponseEntity<BranchPnlDto> getBranchPnl(
            @RequestParam UUID branchId,
            @RequestParam int year,
            @RequestParam int month) {
        
        return ResponseEntity.ok(reportingService.getBranchPnl(branchId, year, month));
    }

    @GetMapping("/subsidy-tracking")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE')")
    public ResponseEntity<List<SubsidyTrackingDto>> getSubsidyTracking() {
        return ResponseEntity.ok(reportingService.getSubsidyTracking(new ReportFilterRequest()));
    }

    @GetMapping(value = "/bureau-data", produces = "text/csv")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE')")
    public ResponseEntity<byte[]> getBureauData(
            @RequestParam int year,
            @RequestParam int month) {
        
        List<BureauDataDto> data = reportingService.getBureauData(year, month);
        
        List<String> headers = List.of("Loan Number", "Borrower Name", "PAN", "Aadhaar Hash", "Disbursed Amount", "Outstanding Amount", "Date Opened", "Loan Status", "Days Past Due");
        
        List<Map<String, Object>> rows = data.stream().map(d -> Map.of(
            "Loan Number", (Object) d.getLoanNumber(),
            "Borrower Name", (Object) d.getBorrowerName(),
            "PAN", (Object) (d.getPanNumber() != null ? d.getPanNumber() : ""),
            "Aadhaar Hash", (Object) (d.getAadhaarHash() != null ? d.getAadhaarHash() : ""),
            "Disbursed Amount", (Object) d.getDisbursedAmount(),
            "Outstanding Amount", (Object) d.getOutstandingAmount(),
            "Date Opened", (Object) (d.getDateOpened() != null ? d.getDateOpened().toString() : ""),
            "Loan Status", (Object) d.getLoanStatus(),
            "Days Past Due", (Object) d.getDaysPastDue()
        )).toList();
        
        byte[] csv = reportingService.exportReport("Bureau Data", ReportFormat.CSV, headers, rows);
        
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.parseMediaType("text/csv"));
        httpHeaders.setContentDispositionFormData("attachment", "bureau_data.csv");
        
        return new ResponseEntity<>(csv, httpHeaders, HttpStatus.OK);
    }

    @GetMapping("/state-regulatory")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE')")
    public ResponseEntity<StateRegulatoryDto> getStateRegulatory() {
        return ResponseEntity.ok(reportingService.getStateRegulatory(new ReportFilterRequest()));
    }

    @GetMapping("/shareholder")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ShareholderDto> getShareholderReport() {
        return ResponseEntity.ok(reportingService.getShareholderReport(new ReportFilterRequest()));
    }

    @PostMapping("/custom")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER')")
    public ResponseEntity<CustomReportDefinitionResponse> saveCustomReport(@RequestBody CustomReportDefinitionRequest request) {
        return new ResponseEntity<>(reportingService.saveCustomReport(request), HttpStatus.CREATED);
    }

    @GetMapping("/custom/{id}/generate")
    @PreAuthorize("hasAnyRole('ADMIN', 'COMPLIANCE', 'BRANCH_MANAGER', 'LOAN_OFFICER')")
    public ResponseEntity<List<Map<String, Object>>> generateCustomReport(@PathVariable UUID id) {
        return ResponseEntity.ok(reportingService.generateCustomReport(id));
    }
}

