package com.translink.api.controller;

import com.translink.api.dto.ApiResponse;
import com.translink.api.dto.VehicleDtos.*;
import com.translink.api.model.Vehicle;
import com.translink.api.model.VehicleDocument;
import com.translink.api.model.VehicleDriver;
import com.translink.api.model.VehicleMaintenance;
import com.translink.api.security.PortalScope;
import com.translink.api.security.UserPrincipal;
import com.translink.api.util.Paging;
import com.translink.api.service.VehicleService;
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
@RequestMapping("/api/v1/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;
    private final PortalScope portalScope;

    public VehicleController(VehicleService vehicleService, PortalScope portalScope) {
        this.vehicleService = vehicleService;
        this.portalScope = portalScope;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VehicleListItemDto>>> getVehicles(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size) {
        String driverId = portalScope.driverId(principal).orElse(null);
        String ownerId = portalScope.ownerId(principal).orElse(null);
        Page<VehicleListItemDto> result;
        if (ownerId != null) {
            result = vehicleService.getVehiclesForOwner(principal.getTenantId(), status, query, ownerId, Paging.of(page, size));
        } else if (driverId != null) {
            result = vehicleService.getVehiclesForDriver(principal.getTenantId(), driverId, Paging.of(page, size));
        } else {
            result = vehicleService.getVehicles(principal.getTenantId(), status, query, Paging.of(page, size));
        }
        return ResponseEntity.ok(ApiResponse.paginated(result.getContent(), page, Paging.effectiveSize(size), result.getTotalElements()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Vehicle>> getVehicleById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok(vehicleService.getVehicleForPortal(
            principal.getTenantId(), id, portalScope.ownerId(principal).orElse(null))));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('vehicle:write') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Vehicle>> createVehicle(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateVehicleRequest req) {
        Vehicle created = vehicleService.createVehicle(principal.getTenantId(), req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('vehicle:write') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Vehicle>> updateVehicle(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @Valid @RequestBody UpdateVehicleRequest req) {
        Vehicle updated = vehicleService.updateVehicle(principal.getTenantId(), id, req);
        return ResponseEntity.ok(ApiResponse.ok(updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('vehicle:delete') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteVehicle(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        vehicleService.deleteVehicle(principal.getTenantId(), id);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", "Vehicle deleted successfully")));
    }

    @PostMapping("/{id}/drivers")
    @PreAuthorize("hasAuthority('vehicle:write') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<VehicleDriver>> linkDriver(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @Valid @RequestBody LinkDriverRequest req) {
        VehicleDriver link = vehicleService.linkDriver(principal.getTenantId(), id, req, principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(link));
    }

    @DeleteMapping("/{id}/drivers/{driverId}")
    @PreAuthorize("hasAuthority('vehicle:write') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, String>>> unlinkDriver(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @PathVariable String driverId) {
        vehicleService.unlinkDriver(id, driverId);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", "Driver unlinked from vehicle successfully")));
    }

    @PostMapping("/{id}/documents")
    @PreAuthorize("hasAuthority('vehicle:write') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<VehicleDocument>> addDocument(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @Valid @RequestBody AddVehicleDocumentRequest req) {
        VehicleDocument doc = vehicleService.addDocument(principal.getTenantId(), id, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(doc));
    }

    @PostMapping("/{id}/maintenance")
    @PreAuthorize("hasAuthority('vehicle:write') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<VehicleMaintenance>> addMaintenance(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @Valid @RequestBody AddVehicleMaintenanceRequest req) {
        VehicleMaintenance m = vehicleService.addMaintenance(principal.getTenantId(), id, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(m));
    }
}
