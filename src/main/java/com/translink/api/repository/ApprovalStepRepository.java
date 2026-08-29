package com.translink.api.repository;

import com.translink.api.model.ApprovalStep;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprovalStepRepository extends JpaRepository<ApprovalStep, String> {
    List<ApprovalStep> findByWorkflowIdOrderByLevelAsc(String workflowId);
    List<ApprovalStep> findByAssignedUserIdAndStatus(String assignedUserId, String status);
}
