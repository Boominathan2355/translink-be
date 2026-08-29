package com.translink.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "trips", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"tenantId", "tripCode"})
})
public class Trip {

    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @Column(nullable = false)
    private String tenantId = "default";

    @Column(nullable = false)
    private String tripCode;

    @Column(nullable = false)
    private String requesterUserId;

    @Column(name = "driver_id")
    private String driverId;

    @Column(name = "vehicle_id")
    private String vehicleId;

    private String approvalWorkflowId;

    @Column(nullable = false)
    private String purpose;

    @Column(nullable = false)
    private String source;

    @Column(nullable = false)
    private String destination;

    // Geocoded pin for each endpoint, captured by the map picker on the request
    // form. Nullable: trips created before the map existed (and API clients that
    // only send text) keep working with source/destination as plain strings.
    private Double sourceLat;
    private Double sourceLng;
    private Double destinationLat;
    private Double destinationLng;

    /** Indian state the trip runs in; set from the source pin when picked on the map. */
    private String state;

    @Column(nullable = false)
    private LocalDateTime pickupAt;

    private LocalDateTime returnAt;
    private String requiredVehicleType;
    private Integer requiredSeats;

    /** Cargo weight in kg. Matched against Vehicle.payloadCapacity when assigning. */
    private BigDecimal loadWeightKg;

    private Integer startOdometer;
    private Integer endOdometer;
    private BigDecimal distanceKm;

    @Column(nullable = false)
    private String status = "DRAFT"; // DRAFT | SUBMITTED | APPROVED | ASSIGNED | IN_PROGRESS | COMPLETED | CLOSED | CANCELLED | REJECTED

    private String cancelReason;
    private String costCenter;

    private int version = 1;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Read-only view over the SAME column driverId writes. Joining a separate
    // driver_id_fk column meant the relation was never populated: assign() sets
    // driverId, and this association always resolved to null on reload.
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "driver_id", referencedColumnName = "id", insertable = false, updatable = false)
    private Driver driver;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vehicle_id", referencedColumnName = "id", insertable = false, updatable = false)
    private Vehicle vehicle;

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<TripPassenger> passengers = new ArrayList<>();

    @OneToMany(mappedBy = "trip", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<TripAssignment> assignments = new ArrayList<>();

    public Trip() {}

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }

    public String getTripCode() { return tripCode; }
    public void setTripCode(String tripCode) { this.tripCode = tripCode; }

    public String getRequesterUserId() { return requesterUserId; }
    public void setRequesterUserId(String requesterUserId) { this.requesterUserId = requesterUserId; }

    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }

    public String getVehicleId() { return vehicleId; }
    public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }

    public String getApprovalWorkflowId() { return approvalWorkflowId; }
    public void setApprovalWorkflowId(String approvalWorkflowId) { this.approvalWorkflowId = approvalWorkflowId; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public Double getSourceLat() { return sourceLat; }
    public void setSourceLat(Double sourceLat) { this.sourceLat = sourceLat; }

    public Double getSourceLng() { return sourceLng; }
    public void setSourceLng(Double sourceLng) { this.sourceLng = sourceLng; }

    public Double getDestinationLat() { return destinationLat; }
    public void setDestinationLat(Double destinationLat) { this.destinationLat = destinationLat; }

    public Double getDestinationLng() { return destinationLng; }
    public void setDestinationLng(Double destinationLng) { this.destinationLng = destinationLng; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public LocalDateTime getPickupAt() { return pickupAt; }
    public void setPickupAt(LocalDateTime pickupAt) { this.pickupAt = pickupAt; }

    public LocalDateTime getReturnAt() { return returnAt; }
    public void setReturnAt(LocalDateTime returnAt) { this.returnAt = returnAt; }

    public String getRequiredVehicleType() { return requiredVehicleType; }
    public void setRequiredVehicleType(String requiredVehicleType) { this.requiredVehicleType = requiredVehicleType; }

    public Integer getRequiredSeats() { return requiredSeats; }
    public void setRequiredSeats(Integer requiredSeats) { this.requiredSeats = requiredSeats; }

    public BigDecimal getLoadWeightKg() { return loadWeightKg; }
    public void setLoadWeightKg(BigDecimal loadWeightKg) { this.loadWeightKg = loadWeightKg; }

    public Integer getStartOdometer() { return startOdometer; }
    public void setStartOdometer(Integer startOdometer) { this.startOdometer = startOdometer; }

    public Integer getEndOdometer() { return endOdometer; }
    public void setEndOdometer(Integer endOdometer) { this.endOdometer = endOdometer; }

    public BigDecimal getDistanceKm() { return distanceKm; }
    public void setDistanceKm(BigDecimal distanceKm) { this.distanceKm = distanceKm; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCancelReason() { return cancelReason; }
    public void setCancelReason(String cancelReason) { this.cancelReason = cancelReason; }

    public String getCostCenter() { return costCenter; }
    public void setCostCenter(String costCenter) { this.costCenter = costCenter; }

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Driver getDriver() { return driver; }
    public void setDriver(Driver driver) { this.driver = driver; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    public List<TripPassenger> getPassengers() { return passengers; }
    public void setPassengers(List<TripPassenger> passengers) { this.passengers = passengers; }

    public List<TripAssignment> getAssignments() { return assignments; }
    public void setAssignments(List<TripAssignment> assignments) { this.assignments = assignments; }
}
