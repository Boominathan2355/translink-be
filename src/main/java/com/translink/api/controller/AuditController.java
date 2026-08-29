package com.translink.api.controller;

import com.translink.api.dto.ApiResponse;
import com.translink.api.model.AuditLog;
import com.translink.api.security.UserPrincipal;
import com.translink.api.util.Paging;
import com.translink.api.service.AuditService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/audit-logs")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('audit:read') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogs(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String action,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size) {
        Page<AuditLog> result = auditService.getAuditLogs(principal.getTenantId(), entityType, action, Paging.of(page, size));
        return ResponseEntity.ok(ApiResponse.paginated(result.getContent(), page, Paging.effectiveSize(size), result.getTotalElements()));
    }
}
