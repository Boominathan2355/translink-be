package com.translink.api.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "approval_workflows")
public class ApprovalWorkflow {

    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @Column(nullable = false)
    private String tenantId = "default";

    @Column(nullable = false)
    private String entityType; // TRIP | EXPENSE | WALLET

    @Column(nullable = false)
    private String entityId;

    @Column(nullable = false)
    private String initiatedByUserId;

    @Column(nullable = false)
    private String status = "IN_PROGRESS"; // IN_PROGRESS | APPROVED | REJECTED | WITHDRAWN | CANCELLED

    private int currentLevel = 1;
    private LocalDateTime startedAt = LocalDateTime.now();
    private LocalDateTime completedAt;
    private int version = 1;

    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ApprovalStep> steps = new ArrayList<>();

    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ApprovalHistory> history = new ArrayList<>();

    public ApprovalWorkflow() {}

    public ApprovalWorkflow(String tenantId, String entityType, String entityId, String initiatedByUserId) {
        this.tenantId = tenantId;
        this.entityType = entityType;
        this.entityId = entityId;
        this.initiatedByUserId = initiatedByUserId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }

    public String getEntityId() { return entityId; }
    public void setEntityId(String entityId) { this.entityId = entityId; }

    public String getInitiatedByUserId() { return initiatedByUserId; }
    public void setInitiatedByUserId(String initiatedByUserId) { this.initiatedByUserId = initiatedByUserId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getCurrentLevel() { return currentLevel; }
    public void setCurrentLevel(int currentLevel) { this.currentLevel = currentLevel; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public List<ApprovalStep> getSteps() { return steps; }
    public void setSteps(List<ApprovalStep> steps) { this.steps = steps; }

    public List<ApprovalHistory> getHistory() { return history; }
    public void setHistory(List<ApprovalHistory> history) { this.history = history; }
}
