package com.translink.api.repository;

import com.translink.api.model.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, String> {
    Optional<Vehicle> findByTenantIdAndVehicleCode(String tenantId, String vehicleCode);
    Optional<Vehicle> findByTenantIdAndRegistrationNumber(String tenantId, String registrationNumber);
    List<Vehicle> findByTenantIdAndIsDeletedFalse(String tenantId);
    List<Vehicle> findByOwnerIdAndIsDeletedFalse(String ownerId);

    @Query("SELECT v FROM Vehicle v WHERE v.tenantId = :tenantId AND v.isDeleted = false AND " +
           "(:status IS NULL OR v.status = :status) AND " +
           "(:query IS NULL OR LOWER(v.vehicleCode) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(v.registrationNumber) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(v.make) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')))")
    Page<Vehicle> searchVehicles(@Param("tenantId") String tenantId, @Param("status") String status, @Param("query") String query, Pageable pageable);

    /** Owner portal: only this owner's vehicles. */
    @Query("SELECT v FROM Vehicle v WHERE v.tenantId = :tenantId AND v.isDeleted = false AND v.owner.id = :ownerId AND " +
           "(:status IS NULL OR v.status = :status) AND " +
           "(:query IS NULL OR LOWER(v.vehicleCode) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(v.registrationNumber) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(v.make) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')))")
    Page<Vehicle> searchVehiclesForOwner(@Param("tenantId") String tenantId, @Param("status") String status,
                                         @Param("query") String query, @Param("ownerId") String ownerId, Pageable pageable);

    /** Driver portal: only vehicles this driver is linked to. */
    @Query("SELECT v FROM Vehicle v WHERE v.tenantId = :tenantId AND v.isDeleted = false AND " +
           "v.id IN (SELECT vd.vehicle.id FROM VehicleDriver vd WHERE vd.driver.id = :driverId)")
    Page<Vehicle> searchVehiclesForDriver(@Param("tenantId") String tenantId, @Param("driverId") String driverId, Pageable pageable);

    long countByTenantIdAndIsDeletedFalse(String tenantId);
    long countByTenantIdAndStatusAndIsDeletedFalse(String tenantId, String status);
}
