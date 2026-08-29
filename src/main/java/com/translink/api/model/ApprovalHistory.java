package com.translink.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "approval_history")
public class ApprovalHistory {

    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    private String stepId;
    private String actorUserId;

    @Column(nullable = false)
    private String action;

    private String comment;
    private Integer fromLevel;
    private Integer toLevel;

    private LocalDateTime createdAt = LocalDateTime.now();

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflow_id", nullable = false)
    private ApprovalWorkflow workflow;

    public ApprovalHistory() {}

    public ApprovalHistory(ApprovalWorkflow workflow, String actorUserId, String action, String comment) {
        this.workflow = workflow;
        this.actorUserId = actorUserId;
        this.action = action;
        this.comment = comment;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getStepId() { return stepId; }
    public void setStepId(String stepId) { this.stepId = stepId; }

    public String getActorUserId() { return actorUserId; }
    public void setActorUserId(String actorUserId) { this.actorUserId = actorUserId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Integer getFromLevel() { return fromLevel; }
    public void setFromLevel(Integer fromLevel) { this.fromLevel = fromLevel; }

    public Integer getToLevel() { return toLevel; }
    public void setToLevel(Integer toLevel) { this.toLevel = toLevel; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public ApprovalWorkflow getWorkflow() { return workflow; }
    public void setWorkflow(ApprovalWorkflow workflow) { this.workflow = workflow; }
}
