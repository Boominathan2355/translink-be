package com.translink.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "vehicles", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"tenantId", "vehicleCode"}),
    @UniqueConstraint(columnNames = {"tenantId", "registrationNumber"})
})
public class Vehicle {

    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @Column(nullable = false)
    private String tenantId = "default";

    @Column(nullable = false)
    private String vehicleCode;

    @Column(nullable = false)
    private String registrationNumber;

    @Column(nullable = false)
    private String type = "SEDAN"; // SEDAN | SUV | HATCHBACK | VAN | BUS | TRUCK | PICKUP

    private String make;
    private String model;
    @Column(name = "vehicle_year")
    private Integer year;
    private String color;

    @Column(nullable = false)
    private String fuelType = "DIESEL"; // PETROL | DIESEL | CNG | ELECTRIC | HYBRID

    private int seatingCapacity = 4;
    private BigDecimal payloadCapacity;
    private int currentOdometer = 0;

    @Column(nullable = false)
    private String status = "AVAILABLE"; // AVAILABLE | ASSIGNED | IN_TRIP | UNDER_MAINTENANCE | RETIRED

    private String depot;

    // Last known position, plotted on the trip request map so a dispatcher can
    // see which vehicles sit near the pickup point. Nullable until a vehicle
    // reports a position (seeded for the sample fleet).
    private Double latitude;
    private Double longitude;

    private boolean isDeleted = false;
    private LocalDateTime deletedAt;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
    private int version = 1;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id", nullable = false)
    private VehicleOwner owner;

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<VehicleDocument> documents = new ArrayList<>();

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<VehicleMaintenance> maintenance = new ArrayList<>();

    @OneToMany(mappedBy = "vehicle", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<VehicleDriver> drivers = new ArrayList<>();

    public Vehicle() {}

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getVehicleCode() { return vehicleCode; }
    public void setVehicleCode(String vehicleCode) { this.vehicleCode = vehicleCode; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getMake() { return make; }
    public void setMake(String make) { this.make = make; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }

    public int getSeatingCapacity() { return seatingCapacity; }
    public void setSeatingCapacity(int seatingCapacity) { this.seatingCapacity = seatingCapacity; }

    public BigDecimal getPayloadCapacity() { return payloadCapacity; }
    public void setPayloadCapacity(BigDecimal payloadCapacity) { this.payloadCapacity = payloadCapacity; }

    public int getCurrentOdometer() { return currentOdometer; }
    public void setCurrentOdometer(int currentOdometer) { this.currentOdometer = currentOdometer; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDepot() { return depot; }
    public void setDepot(String depot) { this.depot = depot; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public boolean isDeleted() { return isDeleted; }
    public void setDeleted(boolean deleted) { isDeleted = deleted; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public VehicleOwner getOwner() { return owner; }
    public void setOwner(VehicleOwner owner) { this.owner = owner; }

    public List<VehicleDocument> getDocuments() { return documents; }
    public void setDocuments(List<VehicleDocument> documents) { this.documents = documents; }

    public List<VehicleMaintenance> getMaintenance() { return maintenance; }
    public void setMaintenance(List<VehicleMaintenance> maintenance) { this.maintenance = maintenance; }

    public List<VehicleDriver> getDrivers() { return drivers; }
    public void setDrivers(List<VehicleDriver> drivers) { this.drivers = drivers; }
}
