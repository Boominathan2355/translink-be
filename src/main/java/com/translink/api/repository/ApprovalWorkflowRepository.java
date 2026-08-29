package com.translink.api.repository;

import com.translink.api.model.ApprovalWorkflow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApprovalWorkflowRepository extends JpaRepository<ApprovalWorkflow, String> {
    Optional<ApprovalWorkflow> findByEntityTypeAndEntityId(String entityType, String entityId);
    List<ApprovalWorkflow> findByTenantIdAndStatus(String tenantId, String status);

    @Query("SELECT w FROM ApprovalWorkflow w WHERE w.tenantId = :tenantId AND " +
           "(:status IS NULL OR w.status = :status)")
    Page<ApprovalWorkflow> searchWorkflows(@Param("tenantId") String tenantId, @Param("status") String status, Pageable pageable);

    long countByTenantIdAndStatus(String tenantId, String status);
}
