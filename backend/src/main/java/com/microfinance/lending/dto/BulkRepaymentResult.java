package com.microfinance.lending.dto;

import java.util.ArrayList;
import java.util.List;

public class BulkRepaymentResult {
    private int totalRows;
    private int successfulRows;
    private int failedRows;
    private List<RowError> errors = new ArrayList<>();

    public BulkRepaymentResult() {}

    public BulkRepaymentResult(int totalRows, int successfulRows, int failedRows, List<RowError> errors) {
        this.totalRows = totalRows;
        this.successfulRows = successfulRows;
        this.failedRows = failedRows;
        this.errors = errors;
    }

    public int getTotalRows() { return totalRows; }
    public void setTotalRows(int totalRows) { this.totalRows = totalRows; }

    public int getSuccessfulRows() { return successfulRows; }
    public void setSuccessfulRows(int successfulRows) { this.successfulRows = successfulRows; }

    public int getFailedRows() { return failedRows; }
    public void setFailedRows(int failedRows) { this.failedRows = failedRows; }

    public List<RowError> getErrors() { return errors; }
    public void setErrors(List<RowError> errors) { this.errors = errors; }

    public static class RowError {
        private int rowNum;
        private String error;

        public RowError() {}

        public RowError(int rowNum, String error) {
            this.rowNum = rowNum;
            this.error = error;
        }

        public int getRowNum() { return rowNum; }
        public void setRowNum(int rowNum) { this.rowNum = rowNum; }

        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }
}
