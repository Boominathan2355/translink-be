package com.translink.api.repository;

import com.translink.api.model.Trip;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, String> {
    Optional<Trip> findByTenantIdAndTripCode(String tenantId, String tripCode);

    @Query("SELECT t FROM Trip t WHERE t.tenantId = :tenantId AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:query IS NULL OR LOWER(t.tripCode) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(t.purpose) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(t.source) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(t.destination) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')))")
    Page<Trip> searchTrips(@Param("tenantId") String tenantId, @Param("status") String status, @Param("query") String query, Pageable pageable);

    /** Driver portal: only trips assigned to this driver. */
    @Query("SELECT t FROM Trip t WHERE t.tenantId = :tenantId AND t.driverId = :driverId AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:query IS NULL OR LOWER(t.tripCode) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(t.source) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(t.destination) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')))")
    Page<Trip> searchTripsForDriver(@Param("tenantId") String tenantId, @Param("status") String status,
                                    @Param("query") String query, @Param("driverId") String driverId, Pageable pageable);

    /** Owner portal: only trips run on a vehicle this owner owns. */
    @Query("SELECT t FROM Trip t WHERE t.tenantId = :tenantId AND " +
           "t.vehicleId IN (SELECT v.id FROM Vehicle v WHERE v.owner.id = :ownerId) AND " +
           "(:status IS NULL OR t.status = :status) AND " +
           "(:query IS NULL OR LOWER(t.tripCode) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(t.source) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')) OR LOWER(t.destination) LIKE LOWER(CONCAT('%', CAST(:query AS string), '%')))")
    Page<Trip> searchTripsForOwner(@Param("tenantId") String tenantId, @Param("status") String status,
                                   @Param("query") String query, @Param("ownerId") String ownerId, Pageable pageable);

    long countByTenantId(String tenantId);
    long countByTenantIdAndStatus(String tenantId, String status);
}
