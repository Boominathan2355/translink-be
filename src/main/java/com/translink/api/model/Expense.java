package com.translink.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "expenses", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"tenantId", "expenseCode"})
})
public class Expense {

    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @Column(nullable = false)
    private String tenantId = "default";

    @Column(nullable = false)
    private String expenseCode;

    @Column(nullable = false)
    private String submittedByUserId;

    private String tripId;
    private String vehicleId;
    private String walletRequestId;
    private String approvalWorkflowId;

    @Column(nullable = false)
    private String category; // FUEL | TOLL | PARKING | MAINTENANCE | DRIVER_ALLOWANCE | FOOD | ACCOMMODATION | OTHER

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private String currency = "INR";

    @Column(nullable = false)
    private LocalDate expenseDate = LocalDate.now();

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String status = "DRAFT"; // DRAFT | SUBMITTED | APPROVED | REJECTED | SETTLED

    private int version = 1;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    @OneToMany(mappedBy = "expense", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ExpenseReceipt> receipts = new ArrayList<>();

    public Expense() {}

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getExpenseCode() { return expenseCode; }
    public void setExpenseCode(String expenseCode) { this.expenseCode = expenseCode; }

    public String getSubmittedByUserId() { return submittedByUserId; }
    public void setSubmittedByUserId(String submittedByUserId) { this.submittedByUserId = submittedByUserId; }

    public String getTripId() { return tripId; }
    public void setTripId(String tripId) { this.tripId = tripId; }

    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }

    public String getWalletRequestId() { return walletRequestId; }
    public void setWalletRequestId(String walletRequestId) { this.walletRequestId = walletRequestId; }

    public String getApprovalWorkflowId() { return approvalWorkflowId; }
    public void setApprovalWorkflowId(String approvalWorkflowId) { this.approvalWorkflowId = approvalWorkflowId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public LocalDate getExpenseDate() { return expenseDate; }
    public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<ExpenseReceipt> getReceipts() { return receipts; }
    public void setReceipts(List<ExpenseReceipt> receipts) { this.receipts = receipts; }
}
