package com.translink.api.repository;

import com.translink.api.model.VehicleMaintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehicleMaintenanceRepository extends JpaRepository<VehicleMaintenance, String> {
    List<VehicleMaintenance> findByVehicleId(String vehicleId);
}
