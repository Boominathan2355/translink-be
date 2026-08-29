package com.translink.api.controller;

import com.translink.api.dto.ApiResponse;
import com.translink.api.dto.ExpenseDtos.*;
import com.translink.api.model.Expense;
import com.translink.api.security.PortalScope;
import com.translink.api.security.UserPrincipal;
import com.translink.api.util.Paging;
import com.translink.api.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final PortalScope portalScope;

    public ExpenseController(ExpenseService expenseService, PortalScope portalScope) {
        this.expenseService = expenseService;
        this.portalScope = portalScope;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Expense>>> getExpenses(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size) {
        String ownerId = portalScope.ownerId(principal).orElse(null);
        boolean isDriver = portalScope.driverId(principal).isPresent();
        Page<Expense> result;
        if (ownerId != null) {
            result = expenseService.getExpensesForOwner(principal.getTenantId(), status, ownerId, Paging.of(page, size));
        } else if (isDriver) {
            result = expenseService.getExpensesForUser(principal.getTenantId(), status, principal.getId(), Paging.of(page, size));
        } else {
            result = expenseService.getExpenses(principal.getTenantId(), status, category, query, Paging.of(page, size));
        }
        return ResponseEntity.ok(ApiResponse.paginated(result.getContent(), page, Paging.effectiveSize(size), result.getTotalElements()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Expense>> getExpenseById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(expenseService.getExpenseById(principal.getTenantId(), id)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('expense:submit') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Expense>> createExpense(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateExpenseRequest req) {
        Expense created = expenseService.createExpense(principal.getTenantId(), principal.getId(), req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('expense:submit') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Expense>> updateExpense(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @Valid @RequestBody UpdateExpenseRequest req) {
        Expense updated = expenseService.updateExpense(principal.getTenantId(), id, req);
        return ResponseEntity.ok(ApiResponse.ok(updated));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAuthority('expense:submit') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Expense>> submitExpense(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        Expense expense = expenseService.submitExpense(principal.getTenantId(), id, principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(expense));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('expense:approve') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Expense>> approveExpense(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        Expense expense = expenseService.approveExpense(principal.getTenantId(), id, principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(expense));
    }

    @PostMapping("/{id}/settle")
    @PreAuthorize("hasAuthority('expense:settle') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Expense>> settleExpense(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        Expense expense = expenseService.settleExpense(principal.getTenantId(), id, principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(expense));
    }
}
