package com.translink.api.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "wallet_requests", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"tenantId", "walletCode"})
})
public class WalletRequest {

    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @Column(nullable = false)
    private String tenantId = "default";

    @Column(nullable = false)
    private String walletCode;

    @Column(nullable = false)
    private String requesterUserId;

    private String tripId;
    private String approvalWorkflowId;

    @Column(nullable = false)
    private BigDecimal requestedAmount;

    private BigDecimal approvedAmount;

    @Column(nullable = false)
    private BigDecimal usedAmount = BigDecimal.ZERO;

    private BigDecimal remainingAmount;

    @Column(nullable = false)
    private String currency = "INR";

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private String status = "DRAFT"; // DRAFT | SUBMITTED | APPROVED | REJECTED | CLOSED

    private String closureType; // FULLY_USED | PARTIALLY_USED | RETURNED
    private String financeNote;

    private int version = 1;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    public WalletRequest() {}

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getWalletCode() { return walletCode; }
    public void setWalletCode(String walletCode) { this.walletCode = walletCode; }

    public String getRequesterUserId() { return requesterUserId; }
    public void setRequesterUserId(String requesterUserId) { this.requesterUserId = requesterUserId; }

    public String getTripId() { return tripId; }
    public void setTripId(String tripId) { this.tripId = tripId; }

    public String getApprovalWorkflowId() { return approvalWorkflowId; }
    public void setApprovalWorkflowId(String approvalWorkflowId) { this.approvalWorkflowId = approvalWorkflowId; }

    public BigDecimal getRequestedAmount() { return requestedAmount; }
    public void setRequestedAmount(BigDecimal requestedAmount) { this.requestedAmount = requestedAmount; }

    public BigDecimal getApprovedAmount() { return approvedAmount; }
    public void setApprovedAmount(BigDecimal approvedAmount) { this.approvedAmount = approvedAmount; }

    public BigDecimal getUsedAmount() { return usedAmount; }
    public void setUsedAmount(BigDecimal usedAmount) { this.usedAmount = usedAmount; }

    public BigDecimal getRemainingAmount() { return remainingAmount; }
    public void setRemainingAmount(BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getClosureType() { return closureType; }
    public void setClosureType(String closureType) { this.closureType = closureType; }

    public String getFinanceNote() { return financeNote; }
    public void setFinanceNote(String financeNote) { this.financeNote = financeNote; }

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
