package com.translink.api.repository;

import com.translink.api.model.VehicleOwner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleOwnerRepository extends JpaRepository<VehicleOwner, String> {
    java.util.Optional<VehicleOwner> findByTenantIdAndLinkedUserId(String tenantId, String linkedUserId);
    Optional<VehicleOwner> findByTenantIdAndOwnerCode(String tenantId, String ownerCode);
    List<VehicleOwner> findByTenantIdAndIsDeletedFalse(String tenantId);

    @Query("SELECT o FROM VehicleOwner o WHERE o.tenantId = :tenantId AND o.isDeleted = false AND " +
           "(:query IS NULL OR LOWER(o.name) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(o.ownerCode) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')))")
    Page<VehicleOwner> searchOwners(@Param("tenantId") String tenantId, @Param("query") String query, Pageable pageable);

    @Query("SELECT COUNT(o) FROM VehicleOwner o WHERE o.tenantId = :tenantId AND o.isDeleted = false")
    long countActive(@Param("tenantId") String tenantId);
}
