package com.translink.api.service;

import com.translink.api.dto.WalletDtos.*;
import com.translink.api.exception.BadRequestException;
import com.translink.api.exception.ResourceNotFoundException;
import com.translink.api.model.ApprovalWorkflow;
import com.translink.api.model.WalletRequest;
import com.translink.api.repository.WalletRequestRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WalletService {

    private final WalletRequestRepository walletRepository;
    private final ApprovalService approvalService;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public WalletService(WalletRequestRepository walletRepository,
                         ApprovalService approvalService,
                         NotificationService notificationService,
                         AuditService auditService) {
        this.walletRepository = walletRepository;
        this.approvalService = approvalService;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    public Page<WalletRequest> getWalletRequests(String tenantId, String status, String query, Pageable pageable) {
        return walletRepository.searchWalletRequests(tenantId, status, query, pageable);
    }

    public List<WalletRequest> getWalletRequestsByTrip(String tripId) {
        return walletRepository.findByTripId(tripId);
    }

    public WalletRequest getWalletRequestById(String tenantId, String id) {
        return walletRepository.findById(id)
            .filter(w -> w.getTenantId().equals(tenantId))
            .orElseThrow(() -> new ResourceNotFoundException("Wallet advance request not found: " + id));
    }

    @Transactional
    public WalletRequest createWalletRequest(String tenantId, String userId, CreateWalletRequest req) {
        long count = walletRepository.countByTenantId(tenantId) + 1;
        String walletCode = String.format("WAL-%04d", count);

        WalletRequest wallet = new WalletRequest();
        wallet.setTenantId(tenantId);
        wallet.setWalletCode(walletCode);
        wallet.setRequesterUserId(userId);
        wallet.setTripId(req.getTripId());
        wallet.setRequestedAmount(req.getRequestedAmount());
        if (req.getCurrency() != null) wallet.setCurrency(req.getCurrency());
        wallet.setReason(req.getReason());
        wallet.setStatus("DRAFT");

        WalletRequest saved = walletRepository.save(wallet);
        auditService.log("wallet.create", "POST", "/api/v1/wallet", "WalletRequest", saved.getId(), null, saved, 201);
        return saved;
    }

    @Transactional
    public WalletRequest submitWalletRequest(String tenantId, String id, String userId) {
        WalletRequest wallet = getWalletRequestById(tenantId, id);
        if (!"DRAFT".equals(wallet.getStatus())) {
            throw new BadRequestException("Wallet advance can only be submitted from DRAFT", "INVALID_STATUS");
        }

        ApprovalWorkflow workflow = approvalService.startWorkflow(wallet.getTenantId(), "WALLET", wallet.getId(), userId);
        wallet.setApprovalWorkflowId(workflow.getId());
        wallet.setStatus("SUBMITTED");

        WalletRequest saved = walletRepository.save(wallet);
        auditService.log("wallet.submit", "POST", "/api/v1/wallet/" + id + "/submit", "WalletRequest", id, null, saved, 200);
        return saved;
    }

    @Transactional
    public WalletRequest approveWalletRequest(String tenantId, String id, ApproveWalletRequest req, String userId) {
        WalletRequest wallet = getWalletRequestById(tenantId, id);

        BigDecimal approved = req != null && req.getApprovedAmount() != null ? req.getApprovedAmount() : wallet.getRequestedAmount();
        wallet.setApprovedAmount(approved);
        wallet.setRemainingAmount(approved);
        wallet.setStatus("APPROVED");

        WalletRequest saved = walletRepository.save(wallet);

        notificationService.create(
            wallet.getTenantId(),
            wallet.getRequesterUserId(),
            "WALLET_APPROVED",
            "Advance Request " + wallet.getWalletCode() + " approved",
            "Approved internal advance: " + wallet.getCurrency() + " " + approved,
            "WALLET",
            wallet.getId()
        );

        auditService.log("wallet.approve", "POST", "/api/v1/wallet/" + id + "/approve", "WalletRequest", id, null, saved, 200);
        return saved;
    }

    @Transactional
    public WalletRequest closeWalletRequest(String tenantId, String id, CloseWalletRequest req) {
        WalletRequest wallet = getWalletRequestById(tenantId, id);
        if (!"APPROVED".equals(wallet.getStatus())) {
            throw new BadRequestException("Wallet advance must be APPROVED before closing", "INVALID_STATUS");
        }

        if (req != null) {
            if (req.getClosureType() != null) wallet.setClosureType(req.getClosureType());
            if (req.getUsedAmount() != null) {
                wallet.setUsedAmount(req.getUsedAmount());
                if (wallet.getApprovedAmount() != null) {
                    wallet.setRemainingAmount(wallet.getApprovedAmount().subtract(req.getUsedAmount()));
                }
            }
            if (req.getFinanceNote() != null) wallet.setFinanceNote(req.getFinanceNote());
        }

        wallet.setStatus("CLOSED");
        WalletRequest saved = walletRepository.save(wallet);
        auditService.log("wallet.close", "POST", "/api/v1/wallet/" + id + "/close", "WalletRequest", id, null, saved, 200);
        return saved;
    }
}
