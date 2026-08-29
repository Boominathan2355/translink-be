package com.translink.api.service;

import com.translink.api.dto.VehicleDtos.*;
import com.translink.api.exception.BadRequestException;
import com.translink.api.exception.ResourceNotFoundException;
import com.translink.api.model.*;
import com.translink.api.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleOwnerRepository ownerRepository;
    private final DriverRepository driverRepository;
    private final VehicleDriverRepository vehicleDriverRepository;
    private final VehicleDocumentRepository documentRepository;
    private final VehicleMaintenanceRepository maintenanceRepository;
    private final AuditService auditService;

    public VehicleService(VehicleRepository vehicleRepository,
                          VehicleOwnerRepository ownerRepository,
                          DriverRepository driverRepository,
                          VehicleDriverRepository vehicleDriverRepository,
                          VehicleDocumentRepository documentRepository,
                          VehicleMaintenanceRepository maintenanceRepository,
                          AuditService auditService) {
        this.vehicleRepository = vehicleRepository;
        this.ownerRepository = ownerRepository;
        this.driverRepository = driverRepository;
        this.vehicleDriverRepository = vehicleDriverRepository;
        this.documentRepository = documentRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.auditService = auditService;
    }

    public Page<VehicleListItemDto> getVehicles(String tenantId, String status, String query, Pageable pageable) {
        return vehicleRepository.searchVehicles(tenantId, status, query, pageable).map(this::mapToListItem);
    }

    /** Owner portal: this owner's vehicles only. */
    public Page<VehicleListItemDto> getVehiclesForOwner(String tenantId, String status, String query, String ownerId, Pageable pageable) {
        return vehicleRepository.searchVehiclesForOwner(tenantId, status, query, ownerId, pageable).map(this::mapToListItem);
    }

    /** Driver portal: vehicles this driver is linked to. */
    public Page<VehicleListItemDto> getVehiclesForDriver(String tenantId, String driverId, Pageable pageable) {
        return vehicleRepository.searchVehiclesForDriver(tenantId, driverId, pageable).map(this::mapToListItem);
    }

    /** Guards vehicle detail so a portal user cannot read another owner's vehicle. */
    public Vehicle getVehicleForPortal(String tenantId, String id, String ownerId) {
        Vehicle v = getVehicleById(tenantId, id);
        if (ownerId != null && (v.getOwner() == null || !ownerId.equals(v.getOwner().getId()))) {
            throw new ResourceNotFoundException("Vehicle not found: " + id);
        }
        return v;
    }

    public List<Vehicle> getAllActiveVehicles(String tenantId) {
        return vehicleRepository.findByTenantIdAndIsDeletedFalse(tenantId);
    }

    public Vehicle getVehicleById(String tenantId, String id) {
        return vehicleRepository.findById(id)
            .filter(v -> !v.isDeleted() && v.getTenantId().equals(tenantId))
            .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + id));
    }

    @Transactional
    public Vehicle createVehicle(String tenantId, CreateVehicleRequest req) {
        String vehicleCode = req.getVehicleCode() == null || req.getVehicleCode().isBlank()
            ? nextVehicleCode(tenantId)
            : req.getVehicleCode().trim();
        if (vehicleRepository.findByTenantIdAndVehicleCode(tenantId, vehicleCode).isPresent()) {
            throw new BadRequestException("Vehicle code already exists: " + vehicleCode, "DUPLICATE_CODE");
        }
        if (vehicleRepository.findByTenantIdAndRegistrationNumber(tenantId, req.getRegistrationNumber()).isPresent()) {
            throw new BadRequestException("Registration number already exists: " + req.getRegistrationNumber(), "DUPLICATE_REG");
        }

        VehicleOwner owner = ownerRepository.findById(req.getOwnerId())
            .orElseThrow(() -> new BadRequestException("Owner not found: " + req.getOwnerId()));

        Vehicle vehicle = new Vehicle();
        vehicle.setTenantId(tenantId);
        vehicle.setOwner(owner);
        vehicle.setVehicleCode(vehicleCode);
        vehicle.setRegistrationNumber(req.getRegistrationNumber());
        if (req.getType() != null) vehicle.setType(req.getType());
        vehicle.setMake(req.getMake());
        vehicle.setModel(req.getModel());
        vehicle.setYear(req.getYear());
        vehicle.setColor(req.getColor());
        if (req.getFuelType() != null) vehicle.setFuelType(req.getFuelType());
        if (req.getSeatingCapacity() != null) vehicle.setSeatingCapacity(req.getSeatingCapacity());
        vehicle.setPayloadCapacity(req.getPayloadCapacity());
        if (req.getCurrentOdometer() != null) vehicle.setCurrentOdometer(req.getCurrentOdometer());
        if (req.getStatus() != null) vehicle.setStatus(req.getStatus());
        vehicle.setDepot(req.getDepot());

        Vehicle saved = vehicleRepository.save(vehicle);
        auditService.log("vehicle.create", "POST", "/api/v1/vehicles", "Vehicle", saved.getId(), null, saved, 201);
        return saved;
    }

    @Transactional
    public Vehicle updateVehicle(String tenantId, String id, UpdateVehicleRequest req) {
        Vehicle vehicle = getVehicleById(tenantId, id);

        if (req.getOwnerId() != null && !req.getOwnerId().equals(vehicle.getOwner().getId())) {
            VehicleOwner owner = ownerRepository.findById(req.getOwnerId())
                .orElseThrow(() -> new BadRequestException("Owner not found: " + req.getOwnerId()));
            vehicle.setOwner(owner);
        }

        if (req.getType() != null) vehicle.setType(req.getType());
        if (req.getMake() != null) vehicle.setMake(req.getMake());
        if (req.getModel() != null) vehicle.setModel(req.getModel());
        if (req.getYear() != null) vehicle.setYear(req.getYear());
        if (req.getColor() != null) vehicle.setColor(req.getColor());
        if (req.getFuelType() != null) vehicle.setFuelType(req.getFuelType());
        if (req.getSeatingCapacity() != null) vehicle.setSeatingCapacity(req.getSeatingCapacity());
        if (req.getPayloadCapacity() != null) vehicle.setPayloadCapacity(req.getPayloadCapacity());
        if (req.getCurrentOdometer() != null) vehicle.setCurrentOdometer(req.getCurrentOdometer());
        if (req.getStatus() != null) vehicle.setStatus(req.getStatus());
        if (req.getDepot() != null) vehicle.setDepot(req.getDepot());

        Vehicle updated = vehicleRepository.save(vehicle);
        auditService.log("vehicle.update", "PATCH", "/api/v1/vehicles/" + id, "Vehicle", id, null, updated, 200);
        return updated;
    }

    @Transactional
    public void deleteVehicle(String tenantId, String id) {
        Vehicle vehicle = getVehicleById(tenantId, id);
        vehicle.setDeleted(true);
        vehicle.setDeletedAt(LocalDateTime.now());
        vehicleRepository.save(vehicle);
        auditService.log("vehicle.delete", "DELETE", "/api/v1/vehicles/" + id, "Vehicle", id, null, null, 200);
    }

    /**
     * BR-V5: Link driver to vehicle. If isPrimary is true, demote existing primary driver atomically.
     */
    @Transactional
    public VehicleDriver linkDriver(String tenantId, String vehicleId, LinkDriverRequest req, String currentUserId) {
        Vehicle vehicle = getVehicleById(tenantId, vehicleId);
        Driver driver = driverRepository.findById(req.getDriverId())
            .orElseThrow(() -> new BadRequestException("Driver not found: " + req.getDriverId()));

        if (req.isPrimary()) {
            vehicleDriverRepository.demoteAllPrimariesForVehicle(vehicleId);
        }

        Optional<VehicleDriver> existing = vehicleDriverRepository.findByVehicleIdAndDriverId(vehicleId, driver.getId());
        VehicleDriver link;
        if (existing.isPresent()) {
            link = existing.get();
            link.setPrimary(req.isPrimary());
            link.setStatus("ACTIVE");
            link.setNotes(req.getNotes());
        } else {
            link = new VehicleDriver(vehicle.getTenantId(), vehicle, driver, req.isPrimary(), currentUserId);
            link.setNotes(req.getNotes());
        }

        VehicleDriver saved = vehicleDriverRepository.save(link);
        auditService.log("vehicle.link_driver", "POST", "/api/v1/vehicles/" + vehicleId + "/drivers", "VehicleDriver", saved.getId(), null, saved, 200);
        return saved;
    }

    @Transactional
    public void unlinkDriver(String vehicleId, String driverId) {
        Optional<VehicleDriver> link = vehicleDriverRepository.findByVehicleIdAndDriverId(vehicleId, driverId);
        if (link.isPresent()) {
            vehicleDriverRepository.delete(link.get());
            auditService.log("vehicle.unlink_driver", "DELETE", "/api/v1/vehicles/" + vehicleId + "/drivers/" + driverId, "VehicleDriver", link.get().getId(), null, null, 200);
        }
    }

    @Transactional
    public VehicleDocument addDocument(String tenantId, String vehicleId, AddVehicleDocumentRequest req) {
        Vehicle vehicle = getVehicleById(tenantId, vehicleId);

        VehicleDocument doc = new VehicleDocument();
        doc.setVehicle(vehicle);
        doc.setType(req.getType());
        doc.setDocumentNumber(req.getDocumentNumber());
        doc.setIssuedDate(req.getIssuedDate());
        doc.setExpiryDate(req.getExpiryDate());
        doc.setIssuingAuthority(req.getIssuingAuthority());
        doc.setFileRef(req.getFileRef());

        return documentRepository.save(doc);
    }

    @Transactional
    public VehicleMaintenance addMaintenance(String tenantId, String vehicleId, AddVehicleMaintenanceRequest req) {
        Vehicle vehicle = getVehicleById(tenantId, vehicleId);

        VehicleMaintenance m = new VehicleMaintenance();
        m.setVehicle(vehicle);
        m.setServiceType(req.getServiceType());
        if (req.getServiceDate() != null) m.setServiceDate(req.getServiceDate());
        m.setOdometerAtService(req.getOdometerAtService());
        m.setServiceCenter(req.getServiceCenter());
        if (req.getCost() != null) m.setCost(req.getCost());
        if (req.getCurrency() != null) m.setCurrency(req.getCurrency());
        m.setParts(req.getParts());
        m.setDescription(req.getDescription());
        m.setNextServiceDate(req.getNextServiceDate());
        m.setNextServiceOdometer(req.getNextServiceOdometer());
        m.setFileRef(req.getFileRef());

        return maintenanceRepository.save(m);
    }

    /**
     * Allocates the next free VEH-#### for a tenant. Counting is only a starting
     * point — soft-deleted vehicles keep their codes, so probe forward until an
     * unused one is found rather than trusting the count alone.
     */
    private String nextVehicleCode(String tenantId) {
        long n = vehicleRepository.countByTenantIdAndIsDeletedFalse(tenantId) + 1;
        while (true) {
            String candidate = String.format("VEH-%04d", n);
            if (vehicleRepository.findByTenantIdAndVehicleCode(tenantId, candidate).isEmpty()) {
                return candidate;
            }
            n++;
        }
    }

    public VehicleListItemDto mapToListItem(Vehicle v) {
        VehicleListItemDto dto = new VehicleListItemDto();
        dto.setId(v.getId());
        dto.setVehicleCode(v.getVehicleCode());
        dto.setRegistrationNumber(v.getRegistrationNumber());
        dto.setType(v.getType());
        dto.setMake(v.getMake());
        dto.setModel(v.getModel());
        dto.setYear(v.getYear());
        dto.setFuelType(v.getFuelType());
        dto.setSeatingCapacity(v.getSeatingCapacity());
        dto.setCurrentOdometer(v.getCurrentOdometer());
        dto.setStatus(v.getStatus());
        dto.setDepot(v.getDepot());
        dto.setLatitude(v.getLatitude());
        dto.setLongitude(v.getLongitude());

        if (v.getOwner() != null) {
            Map<String, Object> oMap = new HashMap<>();
            oMap.put("id", v.getOwner().getId());
            oMap.put("name", v.getOwner().getName());
            oMap.put("ownerCode", v.getOwner().getOwnerCode());
            dto.setOwner(oMap);
        }

        List<Object> driversList = new ArrayList<>();
        Object primaryDriver = null;

        for (VehicleDriver vd : v.getDrivers()) {
            if ("ACTIVE".equalsIgnoreCase(vd.getStatus())) {
                Map<String, Object> dMap = new HashMap<>();
                dMap.put("id", vd.getDriver().getId());
                dMap.put("driverCode", vd.getDriver().getDriverCode());
                dMap.put("name", vd.getDriver().getFullName());
                dMap.put("isPrimary", vd.isPrimary());
                dMap.put("mobile", vd.getDriver().getMobile());

                driversList.add(dMap);
                if (vd.isPrimary()) {
                    primaryDriver = dMap;
                }
            }
        }

        dto.setDrivers(driversList);
        dto.setPrimaryDriver(primaryDriver);
        return dto;
    }
}
