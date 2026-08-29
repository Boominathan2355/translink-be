package com.translink.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "approval_steps")
public class ApprovalStep {

    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @Column(nullable = false)
    private int level = 1;

    @Column(nullable = false)
    private String approverType = "ROLE"; // ROLE | USER

    private String assignedUserId;

    @Column(nullable = false)
    private String status = "PENDING"; // PENDING | APPROVED | REJECTED | CHANGES_REQUESTED

    private String action;
    private String comment;
    private LocalDateTime actedAt;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private ApprovalWorkflow workflow;

    public ApprovalStep() {}

    public ApprovalStep(ApprovalWorkflow workflow, int level, String approverType, String assignedUserId) {
        this.workflow = workflow;
        this.level = level;
        this.approverType = approverType;
        this.assignedUserId = assignedUserId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public String getApproverType() { return approverType; }
    public void setApproverType(String approverType) { this.approverType = approverType; }

    public String getAssignedUserId() { return assignedUserId; }
    public void setAssignedUserId(String assignedUserId) { this.assignedUserId = assignedUserId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public LocalDateTime getActedAt() { return actedAt; }
    public void setActedAt(LocalDateTime actedAt) { this.actedAt = actedAt; }

    public ApprovalWorkflow getWorkflow() { return workflow; }
    public void setWorkflow(ApprovalWorkflow workflow) { this.workflow = workflow; }
}
