package com.translink.api.repository;

import com.translink.api.model.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, String> {
    Optional<Expense> findByTenantIdAndExpenseCode(String tenantId, String expenseCode);
    List<Expense> findByTripId(String tripId);

    @Query("SELECT e FROM Expense e WHERE e.tenantId = :tenantId AND " +
           "(:status IS NULL OR e.status = :status) AND " +
           "(:category IS NULL OR e.category = :category) AND " +
           "(:query IS NULL OR LOWER(e.expenseCode) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(e.description) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')))")
    Page<Expense> searchExpenses(@Param("tenantId") String tenantId, @Param("status") String status, @Param("category") String category, @Param("query") String query, Pageable pageable);

    /** Owner portal: expenses against this owner's vehicles, directly or via a trip. */
    @Query("SELECT e FROM Expense e WHERE e.tenantId = :tenantId AND " +
           "(e.vehicleId IN (SELECT v.id FROM Vehicle v WHERE v.owner.id = :ownerId) OR " +
           " e.tripId IN (SELECT t.id FROM Trip t WHERE t.vehicleId IN (SELECT v2.id FROM Vehicle v2 WHERE v2.owner.id = :ownerId))) AND " +
           "(:status IS NULL OR e.status = :status)")
    Page<Expense> searchExpensesForOwner(@Param("tenantId") String tenantId, @Param("status") String status,
                                         @Param("ownerId") String ownerId, Pageable pageable);

    /** Driver portal: only what this account submitted. */
    @Query("SELECT e FROM Expense e WHERE e.tenantId = :tenantId AND e.submittedByUserId = :userId AND " +
           "(:status IS NULL OR e.status = :status)")
    Page<Expense> searchExpensesForUser(@Param("tenantId") String tenantId, @Param("status") String status,
                                        @Param("userId") String userId, Pageable pageable);

    long countByTenantId(String tenantId);
    long countByTenantIdAndStatus(String tenantId, String status);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.tenantId = :tenantId")
    BigDecimal sumTotalExpenses(@Param("tenantId") String tenantId);

    @Query("SELECT e.category, SUM(e.amount) FROM Expense e WHERE e.tenantId = :tenantId GROUP BY e.category")
    List<Object[]> sumExpensesByCategory(@Param("tenantId") String tenantId);
}
