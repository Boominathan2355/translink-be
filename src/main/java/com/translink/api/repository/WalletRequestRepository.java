package com.translink.api.repository;

import com.translink.api.model.WalletRequest;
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
public interface WalletRequestRepository extends JpaRepository<WalletRequest, String> {
    Optional<WalletRequest> findByTenantIdAndWalletCode(String tenantId, String walletCode);
    List<WalletRequest> findByTripId(String tripId);

    @Query("SELECT w FROM WalletRequest w WHERE w.tenantId = :tenantId AND " +
           "(:status IS NULL OR w.status = :status) AND " +
           "(:query IS NULL OR LOWER(w.walletCode) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(w.reason) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')))")
    Page<WalletRequest> searchWalletRequests(@Param("tenantId") String tenantId, @Param("status") String status, @Param("query") String query, Pageable pageable);

    long countByTenantId(String tenantId);
    long countByTenantIdAndStatus(String tenantId, String status);

    @Query("SELECT COALESCE(SUM(w.requestedAmount), 0) FROM WalletRequest w WHERE w.tenantId = :tenantId")
    BigDecimal sumTotalRequested(@Param("tenantId") String tenantId);

    @Query("SELECT COALESCE(SUM(w.approvedAmount), 0) FROM WalletRequest w WHERE w.tenantId = :tenantId AND w.status = 'APPROVED'")
    BigDecimal sumTotalApproved(@Param("tenantId") String tenantId);
}
