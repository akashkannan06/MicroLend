package com.microfinance.lending.service;

import java.util.List;
import java.util.Map;

public interface PdfExportService {
    byte[] exportToPdf(String title, List<String> headers, List<Map<String, Object>> data);
}
