package com.translink.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class VehicleDtos {

    public static class CreateVehicleRequest {
        @NotBlank(message = "Owner ID is required")
        private String ownerId;

        // Optional: the server allocates the next VEH-#### when this is blank,
        // mirroring how trip codes are issued.
        @Size(max = 20, message = "Vehicle code must not exceed 20 characters")
        private String vehicleCode;

        @NotBlank(message = "Registration number is required")
        @Size(max = 20, message = "Registration number must not exceed 20 characters")
        private String registrationNumber;

        private String type;

        @Size(max = 50, message = "Make must not exceed 50 characters")
        private String make;

        @Size(max = 50, message = "Model must not exceed 50 characters")
        private String model;

        private Integer year;

        private String color;
        private String fuelType;
        private Integer seatingCapacity;
        private BigDecimal payloadCapacity;
        private Integer currentOdometer;
        private String status;
        private String depot;

        public CreateVehicleRequest() {}

        public String getOwnerId() { return ownerId; }
        public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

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

        public Integer getSeatingCapacity() { return seatingCapacity; }
        public void setSeatingCapacity(Integer seatingCapacity) { this.seatingCapacity = seatingCapacity; }

        public BigDecimal getPayloadCapacity() { return payloadCapacity; }
        public void setPayloadCapacity(BigDecimal payloadCapacity) { this.payloadCapacity = payloadCapacity; }

        public Integer getCurrentOdometer() { return currentOdometer; }
        public void setCurrentOdometer(Integer currentOdometer) { this.currentOdometer = currentOdometer; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getDepot() { return depot; }
        public void setDepot(String depot) { this.depot = depot; }
    }

    public static class UpdateVehicleRequest {
        private String ownerId;
        private String type;
        private String make;
        private String model;
        private Integer year;
        private String color;
        private String fuelType;
        private Integer seatingCapacity;
        private BigDecimal payloadCapacity;
        private Integer currentOdometer;
        private String status;
        private String depot;

        public UpdateVehicleRequest() {}

        public String getOwnerId() { return ownerId; }
        public void setOwnerId(String ownerId) { this.ownerId = ownerId; }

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

        public Integer getSeatingCapacity() { return seatingCapacity; }
        public void setSeatingCapacity(Integer seatingCapacity) { this.seatingCapacity = seatingCapacity; }

        public BigDecimal getPayloadCapacity() { return payloadCapacity; }
        public void setPayloadCapacity(BigDecimal payloadCapacity) { this.payloadCapacity = payloadCapacity; }

        public Integer getCurrentOdometer() { return currentOdometer; }
        public void setCurrentOdometer(Integer currentOdometer) { this.currentOdometer = currentOdometer; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getDepot() { return depot; }
        public void setDepot(String depot) { this.depot = depot; }
    }

    public static class LinkDriverRequest {
        @NotBlank(message = "Driver ID is required")
        private String driverId;

        private boolean isPrimary;
        private String notes;

        public LinkDriverRequest() {}

        public String getDriverId() { return driverId; }
        public void setDriverId(String driverId) { this.driverId = driverId; }

        public boolean isPrimary() { return isPrimary; }
        public void setPrimary(boolean primary) { isPrimary = primary; }

        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class AddVehicleDocumentRequest {
        @NotBlank(message = "Document type is required")
        private String type;

        @NotBlank(message = "Document number is required")
        private String documentNumber;

        private LocalDate issuedDate;
        private LocalDate expiryDate;
        private String issuingAuthority;
        private String fileRef;

        public AddVehicleDocumentRequest() {}

        public String getType() { return type; }
        public void setType(String type) { this.type = type; }

        public String getDocumentNumber() { return documentNumber; }
        public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }

        public LocalDate getIssuedDate() { return issuedDate; }
        public void setIssuedDate(LocalDate issuedDate) { this.issuedDate = issuedDate; }

        public LocalDate getExpiryDate() { return expiryDate; }
        public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

        public String getIssuingAuthority() { return issuingAuthority; }
        public void setIssuingAuthority(String issuingAuthority) { this.issuingAuthority = issuingAuthority; }

        public String getFileRef() { return fileRef; }
        public void setFileRef(String fileRef) { this.fileRef = fileRef; }
    }

    public static class AddVehicleMaintenanceRequest {
        @NotBlank(message = "Service type is required")
        private String serviceType;

        private LocalDate serviceDate;
        private Integer odometerAtService;
        private String serviceCenter;
        private BigDecimal cost;
        private String currency;
        private String parts;
        private String description;
        private LocalDate nextServiceDate;
        private Integer nextServiceOdometer;
        private String fileRef;

        public AddVehicleMaintenanceRequest() {}

        public String getServiceType() { return serviceType; }
        public void setServiceType(String serviceType) { this.serviceType = serviceType; }

        public LocalDate getServiceDate() { return serviceDate; }
        public void setServiceDate(LocalDate serviceDate) { this.serviceDate = serviceDate; }

        public Integer getOdometerAtService() { return odometerAtService; }
        public void setOdometerAtService(Integer odometerAtService) { this.odometerAtService = odometerAtService; }

        public String getServiceCenter() { return serviceCenter; }
        public void setServiceCenter(String serviceCenter) { this.serviceCenter = serviceCenter; }

        public BigDecimal getCost() { return cost; }
        public void setCost(BigDecimal cost) { this.cost = cost; }

        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }

        public String getParts() { return parts; }
        public void setParts(String parts) { this.parts = parts; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public LocalDate getNextServiceDate() { return nextServiceDate; }
        public void setNextServiceDate(LocalDate nextServiceDate) { this.nextServiceDate = nextServiceDate; }

        public Integer getNextServiceOdometer() { return nextServiceOdometer; }
        public void setNextServiceOdometer(Integer nextServiceOdometer) { this.nextServiceOdometer = nextServiceOdometer; }

        public String getFileRef() { return fileRef; }
        public void setFileRef(String fileRef) { this.fileRef = fileRef; }
    }

    public static class VehicleListItemDto {
        private String id;
        private String vehicleCode;
        private String registrationNumber;
        private String type;
        private String make;
        private String model;
        private Integer year;
        private String fuelType;
        private Integer seatingCapacity;
        private int currentOdometer;
        private String status;
        private String depot;
        // Last known position, used to plot the vehicle on the trip request map.
        private Double latitude;
        private Double longitude;
        private Object owner;
        private Object primaryDriver;
        private List<Object> drivers;

        public VehicleListItemDto() {}

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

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

        public String getFuelType() { return fuelType; }
        public void setFuelType(String fuelType) { this.fuelType = fuelType; }

        public Integer getSeatingCapacity() { return seatingCapacity; }
        public void setSeatingCapacity(Integer seatingCapacity) { this.seatingCapacity = seatingCapacity; }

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

        public Object getOwner() { return owner; }
        public void setOwner(Object owner) { this.owner = owner; }

        public Object getPrimaryDriver() { return primaryDriver; }
        public void setPrimaryDriver(Object primaryDriver) { this.primaryDriver = primaryDriver; }

        public List<Object> getDrivers() { return drivers; }
        public void setDrivers(List<Object> drivers) { this.drivers = drivers; }
    }
}
