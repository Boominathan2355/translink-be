package com.translink.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class TripDtos {

    public static class CreateTripRequest {
        @NotBlank(message = "Purpose is required")
        private String purpose;

        @NotBlank(message = "Source is required")
        private String source;

        @NotBlank(message = "Destination is required")
        private String destination;

        @NotNull(message = "Pickup time is required")
        private LocalDateTime pickupAt;

        private LocalDateTime returnAt;
        private String requiredVehicleType;
        private Integer requiredSeats;
        private BigDecimal loadWeightKg;
        private String costCenter;
        private List<PassengerItem> passengers;

        /** When true the trip is submitted for approval as part of the create call. */
        private boolean submit;

        // Optional map pins. The text source/destination stay authoritative, so
        // a client that does not use the map picker can omit all of these.
        private Double sourceLat;
        private Double sourceLng;
        private Double destinationLat;
        private Double destinationLng;
        private String state;

        public CreateTripRequest() {}

        public String getPurpose() { return purpose; }
        public void setPurpose(String purpose) { this.purpose = purpose; }

        public String getSource() { return source; }
        public void setSource(String source) { this.source = source; }

        public String getDestination() { return destination; }
        public void setDestination(String destination) { this.destination = destination; }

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

        public String getCostCenter() { return costCenter; }
        public void setCostCenter(String costCenter) { this.costCenter = costCenter; }

        public List<PassengerItem> getPassengers() { return passengers; }
        public void setPassengers(List<PassengerItem> passengers) { this.passengers = passengers; }

        public boolean isSubmit() { return submit; }
        public void setSubmit(boolean submit) { this.submit = submit; }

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
    }

    public static class PassengerItem {
        private String name;
        private String contact;
        private int seatCount = 1;
        private boolean isRequester;

        public PassengerItem() {}

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getContact() { return contact; }
        public void setContact(String contact) { this.contact = contact; }

        public int getSeatCount() { return seatCount; }
        public void setSeatCount(int seatCount) { this.seatCount = seatCount; }

        public boolean isRequester() { return isRequester; }
        public void setRequester(boolean requester) { isRequester = requester; }
    }

    public static class AssignTripRequest {
        @NotBlank(message = "Driver ID is required")
        private String driverId;

        @NotBlank(message = "Vehicle ID is required")
        private String vehicleId;

        private String reason;

        public AssignTripRequest() {}

        public String getDriverId() { return driverId; }
        public void setDriverId(String driverId) { this.driverId = driverId; }

        public String getVehicleId() { return vehicleId; }
        public void setVehicleId(String vehicleId) { this.vehicleId = vehicleId; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    public static class StartTripRequest {
        private Integer startOdometer;

        public StartTripRequest() {}

        public Integer getStartOdometer() { return startOdometer; }
        public void setStartOdometer(Integer startOdometer) { this.startOdometer = startOdometer; }
    }

    public static class CompleteTripRequest {
        private Integer endOdometer;
        private BigDecimal distanceKm;

        public CompleteTripRequest() {}

        public Integer getEndOdometer() { return endOdometer; }
        public void setEndOdometer(Integer endOdometer) { this.endOdometer = endOdometer; }

        public BigDecimal getDistanceKm() { return distanceKm; }
        public void setDistanceKm(BigDecimal distanceKm) { this.distanceKm = distanceKm; }
    }

    public static class CancelTripRequest {
        private String reason;

        public CancelTripRequest() {}

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }
}
