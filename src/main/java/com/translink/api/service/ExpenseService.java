package com.translink.api.service;

import com.translink.api.dto.ExpenseDtos.*;
import com.translink.api.exception.BadRequestException;
import com.translink.api.exception.ResourceNotFoundException;
import com.translink.api.model.ApprovalWorkflow;
import com.translink.api.model.Expense;
import com.translink.api.repository.ExpenseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ApprovalService approvalService;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public ExpenseService(ExpenseRepository expenseRepository,
                          ApprovalService approvalService,
                          NotificationService notificationService,
                          AuditService auditService) {
        this.expenseRepository = expenseRepository;
        this.approvalService = approvalService;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    public Page<Expense> getExpenses(String tenantId, String status, String category, String query, Pageable pageable) {
        return expenseRepository.searchExpenses(tenantId, status, category, query, pageable);
    }

    /** Owner portal: expenses on this owner's vehicles only. */
    public Page<Expense> getExpensesForOwner(String tenantId, String status, String ownerId, Pageable pageable) {
        return expenseRepository.searchExpensesForOwner(tenantId, status, ownerId, pageable);
    }

    /** Driver portal: expenses this account submitted. */
    public Page<Expense> getExpensesForUser(String tenantId, String status, String userId, Pageable pageable) {
        return expenseRepository.searchExpensesForUser(tenantId, status, userId, pageable);
    }

    public List<Expense> getExpensesByTrip(String tripId) {
        return expenseRepository.findByTripId(tripId);
    }

    public Expense getExpenseById(String tenantId, String id) {
        return expenseRepository.findById(id)
            .filter(e -> e.getTenantId().equals(tenantId))
            .orElseThrow(() -> new ResourceNotFoundException("Expense not found: " + id));
    }

    @Transactional
    public Expense createExpense(String tenantId, String userId, CreateExpenseRequest req) {
        long count = expenseRepository.countByTenantId(tenantId) + 1;
        String expenseCode = String.format("EXP-%04d", count);

        Expense expense = new Expense();
        expense.setTenantId(tenantId);
        expense.setExpenseCode(expenseCode);
        expense.setSubmittedByUserId(userId);
        expense.setTripId(req.getTripId());
        expense.setVehicleId(req.getVehicleId());
        expense.setWalletRequestId(req.getWalletRequestId());
        expense.setCategory(req.getCategory());
        expense.setAmount(req.getAmount());
        if (req.getCurrency() != null) expense.setCurrency(req.getCurrency());
        expense.setExpenseDate(req.getExpenseDate() != null ? req.getExpenseDate() : LocalDate.now());
        expense.setDescription(req.getDescription());
        expense.setStatus("DRAFT");

        Expense saved = expenseRepository.save(expense);
        auditService.log("expense.create", "POST", "/api/v1/expenses", "Expense", saved.getId(), null, saved, 201);
        return saved;
    }

    @Transactional
    public Expense updateExpense(String tenantId, String id, UpdateExpenseRequest req) {
        Expense expense = getExpenseById(tenantId, id);
        if (List.of("APPROVED", "SETTLED").contains(expense.getStatus())) {
            throw new BadRequestException("Cannot update an approved or settled expense", "INVALID_STATUS");
        }

        if (req.getCategory() != null) expense.setCategory(req.getCategory());
        if (req.getAmount() != null) expense.setAmount(req.getAmount());
        if (req.getCurrency() != null) expense.setCurrency(req.getCurrency());
        if (req.getExpenseDate() != null) expense.setExpenseDate(req.getExpenseDate());
        if (req.getDescription() != null) expense.setDescription(req.getDescription());

        Expense updated = expenseRepository.save(expense);
        auditService.log("expense.update", "PATCH", "/api/v1/expenses/" + id, "Expense", id, null, updated, 200);
        return updated;
    }

    @Transactional
    public Expense submitExpense(String tenantId, String id, String userId) {
        Expense expense = getExpenseById(tenantId, id);
        if (!"DRAFT".equals(expense.getStatus())) {
            throw new BadRequestException("Expense can only be submitted from DRAFT", "INVALID_STATUS");
        }

        ApprovalWorkflow workflow = approvalService.startWorkflow(expense.getTenantId(), "EXPENSE", expense.getId(), userId);
        expense.setApprovalWorkflowId(workflow.getId());
        expense.setStatus("SUBMITTED");

        Expense saved = expenseRepository.save(expense);
        auditService.log("expense.submit", "POST", "/api/v1/expenses/" + id + "/submit", "Expense", id, null, saved, 200);
        return saved;
    }

    @Transactional
    public Expense approveExpense(String tenantId, String id, String userId) {
        Expense expense = getExpenseById(tenantId, id);
        expense.setStatus("APPROVED");
        Expense saved = expenseRepository.save(expense);

        notificationService.create(
            expense.getTenantId(),
            expense.getSubmittedByUserId(),
            "EXPENSE_APPROVED",
            "Expense " + expense.getExpenseCode() + " approved",
            "Your expense of " + expense.getCurrency() + " " + expense.getAmount() + " (" + expense.getCategory() + ") was approved.",
            "EXPENSE",
            expense.getId()
        );

        auditService.log("expense.approve", "POST", "/api/v1/expenses/" + id + "/approve", "Expense", id, null, saved, 200);
        return saved;
    }

    @Transactional
    public Expense settleExpense(String tenantId, String id, String userId) {
        Expense expense = getExpenseById(tenantId, id);
        if (!"APPROVED".equals(expense.getStatus())) {
            throw new BadRequestException("Expense must be APPROVED before settling", "INVALID_STATUS");
        }

        expense.setStatus("SETTLED");
        Expense saved = expenseRepository.save(expense);

        notificationService.create(
            expense.getTenantId(),
            expense.getSubmittedByUserId(),
            "EXPENSE_SETTLED",
            "Expense " + expense.getExpenseCode() + " settled",
            "Your expense has been processed and settled by finance.",
            "EXPENSE",
            expense.getId()
        );

        auditService.log("expense.settle", "POST", "/api/v1/expenses/" + id + "/settle", "Expense", id, null, saved, 200);
        return saved;
    }
}
