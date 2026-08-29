package com.translink.api.controller;

import com.translink.api.dto.ApiResponse;
import com.translink.api.dto.WalletDtos.*;
import com.translink.api.model.WalletRequest;
import com.translink.api.security.UserPrincipal;
import com.translink.api.util.Paging;
import com.translink.api.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/wallet", "/api/v1/wallet-requests"})
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<WalletRequest>>> getWalletRequests(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size) {
        Page<WalletRequest> result = walletService.getWalletRequests(principal.getTenantId(), status, query, Paging.of(page, size));
        return ResponseEntity.ok(ApiResponse.paginated(result.getContent(), page, Paging.effectiveSize(size), result.getTotalElements()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WalletRequest>> getWalletRequestById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(walletService.getWalletRequestById(principal.getTenantId(), id)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('wallet:request') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<WalletRequest>> createWalletRequest(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateWalletRequest req) {
        WalletRequest created = walletService.createWalletRequest(principal.getTenantId(), principal.getId(), req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAuthority('wallet:request') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<WalletRequest>> submitWalletRequest(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        WalletRequest wallet = walletService.submitWalletRequest(principal.getTenantId(), id, principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(wallet));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('wallet:approve') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<WalletRequest>> approveWalletRequest(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @RequestBody(required = false) ApproveWalletRequest req) {
        WalletRequest wallet = walletService.approveWalletRequest(principal.getTenantId(), id, req, principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(wallet));
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAuthority('wallet:settle') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<WalletRequest>> closeWalletRequest(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @RequestBody(required = false) CloseWalletRequest req) {
        WalletRequest wallet = walletService.closeWalletRequest(principal.getTenantId(), id, req);
        return ResponseEntity.ok(ApiResponse.ok(wallet));
    }
}
