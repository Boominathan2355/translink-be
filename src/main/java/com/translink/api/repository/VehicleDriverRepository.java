package com.translink.api.repository;

import com.translink.api.model.VehicleDriver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleDriverRepository extends JpaRepository<VehicleDriver, String> {
    List<VehicleDriver> findByVehicleIdAndStatus(String vehicleId, String status);
    Optional<VehicleDriver> findByVehicleIdAndDriverId(String vehicleId, String driverId);
    Optional<VehicleDriver> findByVehicleIdAndIsPrimaryTrueAndStatus(String vehicleId, String status);

    @Modifying
    @Query("UPDATE VehicleDriver vd SET vd.isPrimary = false WHERE vd.vehicle.id = :vehicleId")
    void demoteAllPrimariesForVehicle(@Param("vehicleId") String vehicleId);
}
