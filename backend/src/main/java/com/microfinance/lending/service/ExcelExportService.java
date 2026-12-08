package com.microfinance.lending.service;

import java.util.List;
import java.util.Map;

public interface ExcelExportService {
    byte[] exportToExcel(String sheetName, List<String> headers, List<Map<String, Object>> data);
}
