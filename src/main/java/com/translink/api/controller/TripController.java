package com.translink.api.controller;

import com.translink.api.dto.ApiResponse;
import com.translink.api.dto.TripDtos.*;
import com.translink.api.model.Trip;
import com.translink.api.security.PortalScope;
import com.translink.api.security.UserPrincipal;
import com.translink.api.util.Paging;
import com.translink.api.service.TripService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/trips")
public class TripController {

    private final TripService tripService;
    private final PortalScope portalScope;

    public TripController(TripService tripService, PortalScope portalScope) {
        this.tripService = tripService;
        this.portalScope = portalScope;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Trip>>> getTrips(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size) {
        // Portal accounts only ever see their own slice of the fleet.
        String driverId = portalScope.driverId(principal).orElse(null);
        String ownerId = portalScope.ownerId(principal).orElse(null);
        Page<Trip> result;
        if (driverId != null) {
            result = tripService.getTripsForDriver(principal.getTenantId(), status, query, driverId, Paging.of(page, size));
        } else if (ownerId != null) {
            result = tripService.getTripsForOwner(principal.getTenantId(), status, query, ownerId, Paging.of(page, size));
        } else {
            result = tripService.getTrips(principal.getTenantId(), status, query, Paging.of(page, size));
        }
        return ResponseEntity.ok(ApiResponse.paginated(result.getContent(), page, Paging.effectiveSize(size), result.getTotalElements()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Trip>> getTripById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        Trip trip = tripService.getTripForPortal(
            principal.getTenantId(), id,
            portalScope.driverId(principal).orElse(null),
            portalScope.ownerId(principal).orElse(null));
        return ResponseEntity.ok(ApiResponse.ok(trip));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('trip:request') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Trip>> createTrip(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateTripRequest req) {
        Trip created = tripService.createTrip(principal.getTenantId(), principal.getId(), req);
        // The request form offers "submit for approval immediately"; honouring it
        // here saves the client a second round trip and keeps both steps audited.
        if (req.isSubmit()) {
            created = tripService.submitTrip(principal.getTenantId(), created.getId(), principal.getId());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(created));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAuthority('trip:request') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Trip>> submitTrip(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        Trip trip = tripService.submitTrip(principal.getTenantId(), id, principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(trip));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('trip:approve') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Trip>> approveTrip(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        Trip trip = tripService.approveTrip(principal.getTenantId(), id, principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(trip));
    }

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAuthority('trip:assign') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Trip>> assignTrip(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @Valid @RequestBody AssignTripRequest req) {
        Trip trip = tripService.assignTrip(principal.getTenantId(), id, req, principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(trip));
    }

    @PostMapping("/{id}/start")
    @PreAuthorize("hasAuthority('trip:execute') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Trip>> startTrip(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @RequestBody(required = false) StartTripRequest req) {
        Trip trip = tripService.startTrip(principal.getTenantId(), id, req != null ? req : new StartTripRequest());
        return ResponseEntity.ok(ApiResponse.ok(trip));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAuthority('trip:execute') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Trip>> completeTrip(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @RequestBody(required = false) CompleteTripRequest req) {
        Trip trip = tripService.completeTrip(principal.getTenantId(), id, req != null ? req : new CompleteTripRequest());
        return ResponseEntity.ok(ApiResponse.ok(trip));
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("hasAuthority('trip:execute') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Trip>> closeTrip(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id) {
        Trip trip = tripService.closeTrip(principal.getTenantId(), id);
        return ResponseEntity.ok(ApiResponse.ok(trip));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('trip:cancel') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<ApiResponse<Trip>> cancelTrip(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String id,
            @RequestBody(required = false) CancelTripRequest req) {
        Trip trip = tripService.cancelTrip(principal.getTenantId(), id, req != null ? req : new CancelTripRequest());
        return ResponseEntity.ok(ApiResponse.ok(trip));
    }
}
