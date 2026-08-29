package com.translink.api.service;

import com.translink.api.dto.DriverDtos.*;
import com.translink.api.exception.BadRequestException;
import com.translink.api.exception.ResourceNotFoundException;
import com.translink.api.model.Driver;
import com.translink.api.model.DriverDocument;
import com.translink.api.repository.DriverDocumentRepository;
import com.translink.api.repository.DriverRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DriverService {

    private final DriverRepository driverRepository;
    private final DriverDocumentRepository documentRepository;
    private final AuditService auditService;

    public DriverService(DriverRepository driverRepository, DriverDocumentRepository documentRepository, AuditService auditService) {
        this.driverRepository = driverRepository;
        this.documentRepository = documentRepository;
        this.auditService = auditService;
    }

    public Page<Driver> getDrivers(String tenantId, String status, String query, Pageable pageable) {
        return driverRepository.searchDrivers(tenantId, status, query, pageable);
    }

    public List<Driver> getAllActiveDrivers(String tenantId) {
        return driverRepository.findByTenantIdAndIsDeletedFalse(tenantId);
    }

    public Driver getDriverById(String tenantId, String id) {
        return driverRepository.findById(id)
            .filter(d -> !d.isDeleted() && d.getTenantId().equals(tenantId))
            .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + id));
    }

    @Transactional
    public Driver createDriver(String tenantId, CreateDriverRequest req) {
        if (driverRepository.findByTenantIdAndDriverCode(tenantId, req.getDriverCode()).isPresent()) {
            throw new BadRequestException("Driver with code already exists: " + req.getDriverCode(), "DUPLICATE_CODE");
        }

        Driver driver = new Driver();
        driver.setTenantId(tenantId);
        driver.setDriverCode(req.getDriverCode());
        driver.setFirstName(req.getFirstName());
        driver.setLastName(req.getLastName());
        driver.setMobile(req.getMobile());
        driver.setEmail(req.getEmail());
        driver.setLicenceNumber(req.getLicenceNumber());
        driver.setLicenceIssueDate(req.getLicenceIssueDate());
        driver.setLicenceExpiryDate(req.getLicenceExpiryDate());
        driver.setLicenceClass(req.getLicenceClass());
        if (req.getStatus() != null) driver.setStatus(req.getStatus());

        Driver saved = driverRepository.save(driver);
        auditService.log("driver.create", "POST", "/api/v1/drivers", "Driver", saved.getId(), null, saved, 201);
        return saved;
    }

    @Transactional
    public Driver updateDriver(String tenantId, String id, UpdateDriverRequest req) {
        Driver driver = getDriverById(tenantId, id);

        if (req.getFirstName() != null) driver.setFirstName(req.getFirstName());
        if (req.getLastName() != null) driver.setLastName(req.getLastName());
        if (req.getMobile() != null) driver.setMobile(req.getMobile());
        if (req.getEmail() != null) driver.setEmail(req.getEmail());
        if (req.getLicenceNumber() != null) driver.setLicenceNumber(req.getLicenceNumber());
        if (req.getLicenceIssueDate() != null) driver.setLicenceIssueDate(req.getLicenceIssueDate());
        if (req.getLicenceExpiryDate() != null) driver.setLicenceExpiryDate(req.getLicenceExpiryDate());
        if (req.getLicenceClass() != null) driver.setLicenceClass(req.getLicenceClass());
        if (req.getStatus() != null) driver.setStatus(req.getStatus());

        Driver updated = driverRepository.save(driver);
        auditService.log("driver.update", "PATCH", "/api/v1/drivers/" + id, "Driver", id, null, updated, 200);
        return updated;
    }

    @Transactional
    public void deleteDriver(String tenantId, String id) {
        Driver driver = getDriverById(tenantId, id);
        driver.setDeleted(true);
        driver.setDeletedAt(LocalDateTime.now());
        driverRepository.save(driver);
        auditService.log("driver.delete", "DELETE", "/api/v1/drivers/" + id, "Driver", id, null, null, 200);
    }

    @Transactional
    public DriverDocument addDocument(String tenantId, String driverId, AddDriverDocumentRequest req) {
        Driver driver = getDriverById(tenantId, driverId);

        DriverDocument doc = new DriverDocument();
        doc.setDriver(driver);
        doc.setType(req.getType());
        doc.setDocumentNumber(req.getDocumentNumber());
        doc.setIssuedDate(req.getIssuedDate());
        doc.setExpiryDate(req.getExpiryDate());
        doc.setFileRef(req.getFileRef());

        return documentRepository.save(doc);
    }

    @Transactional
    public void deleteDocument(String docId) {
        documentRepository.deleteById(docId);
    }
}
