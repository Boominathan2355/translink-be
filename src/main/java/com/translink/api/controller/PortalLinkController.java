package com.translink.api.controller;

import com.translink.api.dto.ApiResponse;
import com.translink.api.exception.BadRequestException;
import com.translink.api.exception.ResourceNotFoundException;
import com.translink.api.model.Driver;
import com.translink.api.model.User;
import com.translink.api.model.VehicleOwner;
import com.translink.api.repository.DriverRepository;
import com.translink.api.repository.UserRepository;
import com.translink.api.repository.VehicleOwnerRepository;
import com.translink.api.security.UserPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Links a login account to a Driver or Owner master record — the mechanism that
 * grants portal access. Admin only: linkage decides what data an account sees,
 * so handing it out is equivalent to granting access.
 *
 * Body: { "userId": "<user id>" }, or { "userId": null } to revoke.
 */
@RestController
@RequestMapping("/api/v1/portal-links")
@PreAuthorize("hasAuthority('user:manage') or hasAuthority('system:admin') or hasRole('SYSTEM_ADMIN')")
public class PortalLinkController {

    private final DriverRepository driverRepository;
    private final VehicleOwnerRepository ownerRepository;
    private final UserRepository userRepository;

    public PortalLinkController(DriverRepository driverRepository,
                                VehicleOwnerRepository ownerRepository,
                                UserRepository userRepository) {
        this.driverRepository = driverRepository;
        this.ownerRepository = ownerRepository;
        this.userRepository = userRepository;
    }

    @PutMapping("/drivers/{driverId}")
    public ResponseEntity<ApiResponse<Map<String, String>>> linkDriver(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String driverId,
            @RequestBody Map<String, String> body) {
        Driver driver = driverRepository.findById(driverId)
            .filter(d -> d.getTenantId().equals(principal.getTenantId()))
            .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + driverId));

        String userId = resolveUser(principal.getTenantId(), body.get("userId"));
        driver.setLinkedUserId(userId);
        driverRepository.save(driver);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", userId == null ? "Login unlinked" : "Login linked")));
    }

    @PutMapping("/owners/{ownerId}")
    public ResponseEntity<ApiResponse<Map<String, String>>> linkOwner(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String ownerId,
            @RequestBody Map<String, String> body) {
        VehicleOwner owner = ownerRepository.findById(ownerId)
            .filter(o -> o.getTenantId().equals(principal.getTenantId()))
            .orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + ownerId));

        String userId = resolveUser(principal.getTenantId(), body.get("userId"));
        owner.setLinkedUserId(userId);
        ownerRepository.save(owner);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", userId == null ? "Login unlinked" : "Login linked")));
    }

    /** null clears the link; otherwise the user must exist in this tenant. */
    private String resolveUser(String tenantId, String userId) {
        if (userId == null || userId.isBlank()) return null;
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        if (!user.getTenantId().equals(tenantId)) {
            throw new BadRequestException("User belongs to a different tenant");
        }
        return user.getId();
    }
}
