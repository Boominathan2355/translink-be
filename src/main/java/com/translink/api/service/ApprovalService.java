package com.translink.api.service;

import com.translink.api.dto.ApprovalDtos.ApprovalActionRequest;
import com.translink.api.exception.BadRequestException;
import com.translink.api.exception.ResourceNotFoundException;
import com.translink.api.model.ApprovalHistory;
import com.translink.api.model.ApprovalStep;
import com.translink.api.model.ApprovalWorkflow;
import com.translink.api.repository.ApprovalHistoryRepository;
import com.translink.api.repository.ApprovalStepRepository;
import com.translink.api.repository.ApprovalWorkflowRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApprovalService {

    private final ApprovalWorkflowRepository workflowRepository;
    private final ApprovalStepRepository stepRepository;
    private final ApprovalHistoryRepository historyRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public ApprovalService(ApprovalWorkflowRepository workflowRepository,
                           ApprovalStepRepository stepRepository,
                           ApprovalHistoryRepository historyRepository,
                           NotificationService notificationService,
                           AuditService auditService) {
        this.workflowRepository = workflowRepository;
        this.stepRepository = stepRepository;
        this.historyRepository = historyRepository;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    @Transactional
    public ApprovalWorkflow startWorkflow(String tenantId, String entityType, String entityId, String userId) {
        ApprovalWorkflow workflow = new ApprovalWorkflow(tenantId, entityType, entityId, userId);
        ApprovalWorkflow saved = workflowRepository.save(workflow);

        ApprovalStep step = new ApprovalStep(saved, 1, "ROLE", null);
        stepRepository.save(step);

        ApprovalHistory history = new ApprovalHistory(saved, userId, "INITIATE", "Workflow submitted for approval");
        historyRepository.save(history);

        return saved;
    }

    public Page<ApprovalWorkflow> getPendingApprovals(String tenantId, String status, Pageable pageable) {
        return workflowRepository.searchWorkflows(tenantId, status, pageable);
    }

    public ApprovalWorkflow getWorkflowById(String tenantId, String id) {
        return workflowRepository.findById(id)
            .filter(w -> w.getTenantId().equals(tenantId))
            .orElseThrow(() -> new ResourceNotFoundException("Workflow not found: " + id));
    }

    @Transactional
    public ApprovalWorkflow processAction(String tenantId, String workflowId, ApprovalActionRequest req, String actorUserId) {
        ApprovalWorkflow workflow = getWorkflowById(tenantId, workflowId);

        String action = req.getAction().toUpperCase();
        if (!List.of("APPROVE", "REJECT", "CHANGES_REQUESTED").contains(action)) {
            throw new BadRequestException("Invalid approval action: " + action, "INVALID_ACTION");
        }

        List<ApprovalStep> steps = stepRepository.findByWorkflowIdOrderByLevelAsc(workflowId);
        ApprovalStep currentStep = steps.stream()
            .filter(s -> "PENDING".equals(s.getStatus()))
            .findFirst()
            .orElse(null);

        if (currentStep != null) {
            currentStep.setStatus(action.equals("APPROVE") ? "APPROVED" : (action.equals("REJECT") ? "REJECTED" : "CHANGES_REQUESTED"));
            currentStep.setAction(action);
            currentStep.setComment(req.getComment());
            currentStep.setActedAt(LocalDateTime.now());
            stepRepository.save(currentStep);
        }

        if ("APPROVE".equals(action)) {
            workflow.setStatus("APPROVED");
            workflow.setCompletedAt(LocalDateTime.now());
        } else if ("REJECT".equals(action)) {
            workflow.setStatus("REJECTED");
            workflow.setCompletedAt(LocalDateTime.now());
        } else {
            workflow.setStatus("CHANGES_REQUESTED");
        }

        ApprovalWorkflow saved = workflowRepository.save(workflow);

        ApprovalHistory history = new ApprovalHistory(workflow, actorUserId, action, req.getComment());
        historyRepository.save(history);

        notificationService.create(
            workflow.getTenantId(),
            workflow.getInitiatedByUserId(),
            "APPROVAL_" + action,
            "Your " + workflow.getEntityType() + " request was " + action.toLowerCase().replace('_', ' '),
            req.getComment(),
            workflow.getEntityType(),
            workflow.getEntityId()
        );

        auditService.log("approval.action", "POST", "/api/v1/approvals/" + workflowId + "/action", "ApprovalWorkflow", workflowId, null, saved, 200);

        return saved;
    }
}
