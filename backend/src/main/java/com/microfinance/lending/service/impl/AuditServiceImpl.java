package com.microfinance.lending.service.impl;

import com.microfinance.lending.entity.AuditLog;
import com.microfinance.lending.repository.AuditLogRepository;
import com.microfinance.lending.service.AuditService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import com.microfinance.lending.dto.AuditLogResponse;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuditServiceImpl implements AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditServiceImpl.class);

    private final AuditLogRepository auditLogRepository;

    public AuditServiceImpl(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Override
    public void logAction(String entityName, String entityId, String action, String oldValue, String newValue) {
        UUID performedBy = getCurrentUserId();
        logAction(entityName, entityId, action, performedBy, oldValue, newValue);
    }

    @Override
    public void logAction(String entityName, String entityId, String action, UUID performedBy, String oldValue, String newValue) {
        try {
            AuditLog auditLog = new AuditLog();
            auditLog.setEntityName(entityName);
            auditLog.setEntityId(entityId);
            auditLog.setAction(action);
            auditLog.setPerformedBy(performedBy);
            auditLog.setOldValue(oldValue);
            auditLog.setNewValue(newValue);
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to write audit log for entity {} ({}) action {}", entityName, entityId, action, e);
        }
    }

    @Override
    public List<AuditLogResponse> getRecentLogs(int limit) {
        return auditLogRepository.findAll(PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt")))
                .stream()
                .map(log -> {
                    AuditLogResponse dto = new AuditLogResponse();
                    dto.setLogId(log.getLogId());
                    dto.setEntityName(log.getEntityName());
                    dto.setEntityId(log.getEntityId());
                    dto.setAction(log.getAction());
                    dto.setPerformedBy(log.getPerformedBy());
                    dto.setOldValue(log.getOldValue());
                    dto.setNewValue(log.getNewValue());
                    dto.setTimestamp(log.getCreatedAt());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    private UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof com.microfinance.lending.entity.User) {
            com.microfinance.lending.entity.User user = (com.microfinance.lending.entity.User) authentication.getPrincipal();
            return user.getId();
        }
        return null;
    }
}
