package com.translink.api.controller;

import com.translink.api.dto.ApiResponse;
import com.translink.api.dto.ApprovalDtos.ApprovalActionRequest;
import com.translink.api.model.ApprovalWorkflow;
import com.translink.api.security.UserPrincipal;
import com.translink.api.util.Paging;
import com.translink.api.service.ApprovalService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/approvals")
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ApprovalWorkflow>>> getApprovals(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false, defaultValue = "IN_PROGRESS") String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size) {
        Page<ApprovalWorkflow> result = approvalService.getPendingApprovals(principal.getTenantId(), status, Paging.of(page, size));
        return ResponseEntity.ok(ApiResponse.paginated(result.getContent(), page, Paging.effectiveSize(size), result.getTotalElements()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ApprovalWorkflow>> getApprovalById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(approvalService.getWorkflowById(principal.getTenantId(), id)));
    }

    @PostMapping("/{id}/action")
    @PreAuthorize("hasAuthority('trip:approve') or hasAuthority('expense:approve') or hasAuthority('wallet:approve') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<ApprovalWorkflow>> processAction(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @Valid @RequestBody ApprovalActionRequest req) {
        ApprovalWorkflow workflow = approvalService.processAction(principal.getTenantId(), id, req, principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(workflow));
    }
}
