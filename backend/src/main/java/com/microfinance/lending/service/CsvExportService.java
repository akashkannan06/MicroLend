package com.microfinance.lending.service;

import java.util.List;
import java.util.Map;

public interface CsvExportService {
    byte[] exportToCsv(List<String> headers, List<Map<String, Object>> data);
}
