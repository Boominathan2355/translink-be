package com.translink.api.security;

import com.translink.api.repository.DriverRepository;
import com.translink.api.repository.VehicleOwnerRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Resolves whether the caller is a portal user rather than staff.
 *
 * An account is portal-scoped purely by linkage: a User referenced by a Driver
 * or VehicleOwner record only ever sees that record's own data. Staff accounts
 * are never linked, so this cannot accidentally restrict an admin.
 */
@Component
public class PortalScope {

    private final DriverRepository driverRepository;
    private final VehicleOwnerRepository ownerRepository;

    public PortalScope(DriverRepository driverRepository, VehicleOwnerRepository ownerRepository) {
        this.driverRepository = driverRepository;
        this.ownerRepository = ownerRepository;
    }

    /** The Driver record this caller signs in as, if any. */
    public Optional<String> driverId(UserPrincipal principal) {
        return driverRepository.findByTenantIdAndLinkedUserId(principal.getTenantId(), principal.getId())
            .map(d -> d.getId());
    }

    /** The VehicleOwner record this caller signs in as, if any. */
    public Optional<String> ownerId(UserPrincipal principal) {
        return ownerRepository.findByTenantIdAndLinkedUserId(principal.getTenantId(), principal.getId())
            .map(o -> o.getId());
    }

    public boolean isPortalUser(UserPrincipal principal) {
        return driverId(principal).isPresent() || ownerId(principal).isPresent();
    }
}
