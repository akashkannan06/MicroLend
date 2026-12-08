package com.microfinance.lending.service;

import com.microfinance.lending.service.impl.CsvExportServiceImpl;
import com.microfinance.lending.service.impl.ExcelExportServiceImpl;
import com.microfinance.lending.service.impl.PdfExportServiceImpl;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class ExportServiceTest {
    private final PdfExportService pdfExportService = new PdfExportServiceImpl();
    private final ExcelExportService excelExportService = new ExcelExportServiceImpl();
    private final CsvExportService csvExportService = new CsvExportServiceImpl();

    @Test
    void testPdfGeneration() {
        List<String> headers = List.of("ID", "Name");
        List<Map<String, Object>> data = List.of(Map.of("ID", 1, "Name", "Test"));
        byte[] pdf = pdfExportService.exportToPdf("Test Report", headers, data);
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
    }

    @Test
    void testExcelGeneration() {
        List<String> headers = List.of("ID", "Name");
        List<Map<String, Object>> data = List.of(Map.of("ID", 1, "Name", "Test"));
        byte[] excel = excelExportService.exportToExcel("Test Sheet", headers, data);
        assertNotNull(excel);
        assertTrue(excel.length > 0);
    }

    @Test
    void testCsvGeneration() {
        List<String> headers = List.of("ID", "Name");
        List<Map<String, Object>> data = List.of(Map.of("ID", 1, "Name", "Test"));
        byte[] csv = csvExportService.exportToCsv(headers, data);
        assertNotNull(csv);
        assertTrue(csv.length > 0);
    }
}
