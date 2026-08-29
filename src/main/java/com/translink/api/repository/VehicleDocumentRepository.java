package com.translink.api.repository;

import com.translink.api.model.VehicleDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehicleDocumentRepository extends JpaRepository<VehicleDocument, String> {
    List<VehicleDocument> findByVehicleId(String vehicleId);
}
