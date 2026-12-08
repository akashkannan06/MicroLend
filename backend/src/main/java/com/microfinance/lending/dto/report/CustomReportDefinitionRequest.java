package com.microfinance.lending.dto.report;
import java.util.List;
import java.util.Map;

public class CustomReportDefinitionRequest {
    private String name;
    private String description;
    private List<String> selectedFields;
    private Map<String, Object> filters;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<String> getSelectedFields() { return selectedFields; }
    public void setSelectedFields(List<String> selectedFields) { this.selectedFields = selectedFields; }
    public Map<String, Object> getFilters() { return filters; }
    public void setFilters(Map<String, Object> filters) { this.filters = filters; }
}
