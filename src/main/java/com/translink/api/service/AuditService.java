package com.translink.api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.translink.api.model.AuditLog;
import com.translink.api.repository.AuditLogRepository;
import com.translink.api.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);
    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditService(AuditLogRepository auditLogRepository, ObjectMapper objectMapper) {
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
    }

    public void log(String action, String method, String path, String entityType, String entityId, Object before, Object after, int status) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String userId = null;
            String actorName = "Anonymous";
            String tenantId = "default";

            if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
                userId = principal.getId();
                actorName = principal.getName();
                tenantId = principal.getTenantId();
            }

            AuditLog entry = new AuditLog(tenantId, userId, actorName, action, method, path, entityType, entityId, status);
            if (before != null) {
                entry.setBeforeJson(objectMapper.writeValueAsString(before));
            }
            if (after != null) {
                entry.setAfterJson(objectMapper.writeValueAsString(after));
            }

            auditLogRepository.save(entry);
        } catch (Exception ex) {
            log.warn("Failed to record audit log: {}", ex.getMessage());
        }
    }

    public Page<AuditLog> getAuditLogs(String tenantId, String entityType, String action, Pageable pageable) {
        return auditLogRepository.searchAuditLogs(tenantId, entityType, action, pageable);
    }
}
