package com.translink.api.controller;

import com.translink.api.dto.ApiResponse;
import com.translink.api.dto.DriverDtos.*;
import com.translink.api.model.Driver;
import com.translink.api.model.DriverDocument;
import com.translink.api.security.UserPrincipal;
import com.translink.api.util.Paging;
import com.translink.api.service.DriverService;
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
@RequestMapping("/api/v1/drivers")
public class DriverController {

    private final DriverService driverService;

    public DriverController(DriverService driverService) {
        this.driverService = driverService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Driver>>> getDrivers(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size) {
        Page<Driver> result = driverService.getDrivers(principal.getTenantId(), status, query, Paging.of(page, size));
        return ResponseEntity.ok(ApiResponse.paginated(result.getContent(), page, Paging.effectiveSize(size), result.getTotalElements()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Driver>> getDriverById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(driverService.getDriverById(principal.getTenantId(), id)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('driver:write') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Driver>> createDriver(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateDriverRequest req) {
        Driver created = driverService.createDriver(principal.getTenantId(), req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('driver:write') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Driver>> updateDriver(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @Valid @RequestBody UpdateDriverRequest req) {
        Driver updated = driverService.updateDriver(principal.getTenantId(), id, req);
        return ResponseEntity.ok(ApiResponse.ok(updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('driver:delete') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteDriver(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        driverService.deleteDriver(principal.getTenantId(), id);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", "Driver deleted successfully")));
    }

    @PostMapping("/{id}/documents")
    @PreAuthorize("hasAuthority('driver:write') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<DriverDocument>> addDocument(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @Valid @RequestBody AddDriverDocumentRequest req) {
        DriverDocument doc = driverService.addDocument(principal.getTenantId(), id, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(doc));
    }

    @DeleteMapping("/{driverId}/documents/{docId}")
    @PreAuthorize("hasAuthority('driver:delete') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteDocument(
            @PathVariable String driverId,
            @PathVariable String docId) {
        driverService.deleteDocument(docId);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", "Document deleted successfully")));
    }
}
