package com.translink.api.service;

import com.translink.api.dto.OwnerDtos.*;
import com.translink.api.exception.BadRequestException;
import com.translink.api.exception.ResourceNotFoundException;
import com.translink.api.model.Vehicle;
import com.translink.api.model.VehicleOwner;
import com.translink.api.repository.VehicleOwnerRepository;
import com.translink.api.repository.VehicleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OwnerService {

    private final VehicleOwnerRepository ownerRepository;
    private final VehicleRepository vehicleRepository;
    private final AuditService auditService;

    public OwnerService(VehicleOwnerRepository ownerRepository, VehicleRepository vehicleRepository, AuditService auditService) {
        this.ownerRepository = ownerRepository;
        this.vehicleRepository = vehicleRepository;
        this.auditService = auditService;
    }

    public Page<VehicleOwner> getOwners(String tenantId, String query, Pageable pageable) {
        return ownerRepository.searchOwners(tenantId, query, pageable);
    }

    public List<VehicleOwner> getAllActiveOwners(String tenantId) {
        return ownerRepository.findByTenantIdAndIsDeletedFalse(tenantId);
    }

    public VehicleOwner getOwnerById(String tenantId, String id) {
        return ownerRepository.findById(id)
            .filter(o -> !o.isDeleted() && o.getTenantId().equals(tenantId))
            .orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + id));
    }

    @Transactional
    public VehicleOwner createOwner(String tenantId, CreateOwnerRequest req) {
        if (ownerRepository.findByTenantIdAndOwnerCode(tenantId, req.getOwnerCode()).isPresent()) {
            throw new BadRequestException("Owner with code already exists: " + req.getOwnerCode(), "DUPLICATE_CODE");
        }

        VehicleOwner owner = new VehicleOwner();
        owner.setTenantId(tenantId);
        owner.setOwnerCode(req.getOwnerCode());
        owner.setName(req.getName());
        if (req.getOwnerType() != null) owner.setOwnerType(req.getOwnerType());
        owner.setContactPerson(req.getContactPerson());
        owner.setEmail(req.getEmail());
        owner.setPhone(req.getPhone());
        if (req.getOwnershipType() != null) owner.setOwnershipType(req.getOwnershipType());
        owner.setGstin(req.getGstin());
        owner.setPan(req.getPan());
        owner.setAddress(req.getAddress());

        VehicleOwner saved = ownerRepository.save(owner);
        auditService.log("owner.create", "POST", "/api/v1/owners", "VehicleOwner", saved.getId(), null, saved, 201);
        return saved;
    }

    @Transactional
    public VehicleOwner updateOwner(String tenantId, String id, UpdateOwnerRequest req) {
        VehicleOwner owner = getOwnerById(tenantId, id);

        if (req.getName() != null) owner.setName(req.getName());
        if (req.getOwnerType() != null) owner.setOwnerType(req.getOwnerType());
        if (req.getContactPerson() != null) owner.setContactPerson(req.getContactPerson());
        if (req.getEmail() != null) owner.setEmail(req.getEmail());
        if (req.getPhone() != null) owner.setPhone(req.getPhone());
        if (req.getOwnershipType() != null) owner.setOwnershipType(req.getOwnershipType());
        if (req.getGstin() != null) owner.setGstin(req.getGstin());
        if (req.getPan() != null) owner.setPan(req.getPan());
        if (req.getAddress() != null) owner.setAddress(req.getAddress());
        if (req.getIsActive() != null) owner.setActive(req.getIsActive());

        VehicleOwner updated = ownerRepository.save(owner);
        auditService.log("owner.update", "PATCH", "/api/v1/owners/" + id, "VehicleOwner", id, null, updated, 200);
        return updated;
    }

    @Transactional
    public void deleteOwner(String tenantId, String id) {
        VehicleOwner owner = getOwnerById(tenantId, id);

        // BR-V6 guard: check active vehicles linked to this owner
        List<Vehicle> activeVehicles = vehicleRepository.findByOwnerIdAndIsDeletedFalse(id);
        if (!activeVehicles.isEmpty()) {
            throw new BadRequestException("Cannot delete owner with active vehicles attached (" + activeVehicles.size() + " vehicles)", "OWNER_HAS_VEHICLES");
        }

        owner.setDeleted(true);
        owner.setDeletedAt(LocalDateTime.now());
        ownerRepository.save(owner);
        auditService.log("owner.delete", "DELETE", "/api/v1/owners/" + id, "VehicleOwner", id, null, null, 200);
    }
}
