package com.microfinance.lending.service;

import java.util.UUID;

public interface AuditService {
    void logAction(String entityName, String entityId, String action, String oldValue, String newValue);
    void logAction(String entityName, String entityId, String action, UUID performedBy, String oldValue, String newValue);
    java.util.List<com.microfinance.lending.dto.AuditLogResponse> getRecentLogs(int limit);
}
