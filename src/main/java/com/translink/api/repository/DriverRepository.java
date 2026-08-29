package com.translink.api.repository;

import com.translink.api.model.Driver;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, String> {
    java.util.Optional<Driver> findByTenantIdAndLinkedUserId(String tenantId, String linkedUserId);
    Optional<Driver> findByTenantIdAndDriverCode(String tenantId, String driverCode);
    List<Driver> findByTenantIdAndIsDeletedFalse(String tenantId);

    @Query("SELECT d FROM Driver d WHERE d.tenantId = :tenantId AND d.isDeleted = false AND " +
           "(:status IS NULL OR d.status = :status) AND " +
           "(:query IS NULL OR LOWER(d.firstName) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(d.lastName) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(d.driverCode) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR d.mobile LIKE CONCAT('%', CAST(:query AS string), '%'))")
    Page<Driver> searchDrivers(@Param("tenantId") String tenantId, @Param("status") String status, @Param("query") String query, Pageable pageable);

    long countByTenantIdAndIsDeletedFalse(String tenantId);
    long countByTenantIdAndStatusAndIsDeletedFalse(String tenantId, String status);
}
