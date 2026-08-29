package com.translink.api.controller;

import com.translink.api.dto.ApiResponse;
import com.translink.api.dto.OwnerDtos.*;
import com.translink.api.model.VehicleOwner;
import com.translink.api.security.UserPrincipal;
import com.translink.api.util.Paging;
import com.translink.api.service.OwnerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/owners")
public class OwnerController {

    private final OwnerService ownerService;

    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VehicleOwner>>> getOwners(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size) {
        Page<VehicleOwner> result = ownerService.getOwners(principal.getTenantId(), query, Paging.of(page, size));
        return ResponseEntity.ok(ApiResponse.paginated(result.getContent(), page, Paging.effectiveSize(size), result.getTotalElements()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<VehicleOwner>> getOwnerById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(ownerService.getOwnerById(principal.getTenantId(), id)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('owner:write') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<VehicleOwner>> createOwner(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateOwnerRequest req) {
        VehicleOwner created = ownerService.createOwner(principal.getTenantId(), req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('owner:write') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<VehicleOwner>> updateOwner(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @Valid @RequestBody UpdateOwnerRequest req) {
        VehicleOwner updated = ownerService.updateOwner(principal.getTenantId(), id, req);
        return ResponseEntity.ok(ApiResponse.ok(updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('owner:delete') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteOwner(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        ownerService.deleteOwner(principal.getTenantId(), id);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", "Owner deleted successfully")));
    }
}
