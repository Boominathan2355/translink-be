package com.translink.api.repository;

import com.translink.api.model.ApprovalHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApprovalHistoryRepository extends JpaRepository<ApprovalHistory, String> {
    List<ApprovalHistory> findByWorkflowIdOrderByCreatedAtDesc(String workflowId);
}
