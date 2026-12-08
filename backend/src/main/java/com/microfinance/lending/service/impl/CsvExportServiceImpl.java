package com.microfinance.lending.service.impl;

import com.microfinance.lending.service.CsvExportService;
import com.opencsv.CSVWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Service
public class CsvExportServiceImpl implements CsvExportService {

    @Override
    public byte[] exportToCsv(List<String> headers, List<Map<String, Object>> data) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(out, StandardCharsets.UTF_8);
             CSVWriter csvWriter = new CSVWriter(writer)) {

            String[] headerArray = headers.toArray(new String[0]);
            csvWriter.writeNext(headerArray);

            for (Map<String, Object> rowMap : data) {
                String[] row = new String[headers.size()];
                for (int i = 0; i < headers.size(); i++) {
                    Object value = rowMap.get(headers.get(i));
                    row[i] = value != null ? value.toString() : "";
                }
                csvWriter.writeNext(row);
            }

            csvWriter.flush();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating CSV: " + e.getMessage(), e);
        }
    }
}
