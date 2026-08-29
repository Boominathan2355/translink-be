package com.translink.api.service;

import com.translink.api.dto.TripDtos.*;
import com.translink.api.exception.BadRequestException;
import com.translink.api.exception.ResourceNotFoundException;
import com.translink.api.model.*;
import com.translink.api.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TripService {

    private final TripRepository tripRepository;
    private final TripPassengerRepository passengerRepository;
    private final TripAssignmentRepository assignmentRepository;
    private final VehicleRepository vehicleRepository;
    private final DriverRepository driverRepository;
    private final ApprovalService approvalService;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public TripService(TripRepository tripRepository,
                       TripPassengerRepository passengerRepository,
                       TripAssignmentRepository assignmentRepository,
                       VehicleRepository vehicleRepository,
                       DriverRepository driverRepository,
                       ApprovalService approvalService,
                       NotificationService notificationService,
                       AuditService auditService) {
        this.tripRepository = tripRepository;
        this.passengerRepository = passengerRepository;
        this.assignmentRepository = assignmentRepository;
        this.vehicleRepository = vehicleRepository;
        this.driverRepository = driverRepository;
        this.approvalService = approvalService;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    public Page<Trip> getTrips(String tenantId, String status, String query, Pageable pageable) {
        return tripRepository.searchTrips(tenantId, status, query, pageable);
    }

    /** Driver portal: trips assigned to this driver only. */
    public Page<Trip> getTripsForDriver(String tenantId, String status, String query, String driverId, Pageable pageable) {
        return tripRepository.searchTripsForDriver(tenantId, status, query, driverId, pageable);
    }

    /** Owner portal: trips on this owner's vehicles only. */
    public Page<Trip> getTripsForOwner(String tenantId, String status, String query, String ownerId, Pageable pageable) {
        return tripRepository.searchTripsForOwner(tenantId, status, query, ownerId, pageable);
    }

    /** Guards detail access so a portal user cannot read someone else's trip by id. */
    public Trip getTripForPortal(String tenantId, String id, String driverId, String ownerId) {
        Trip trip = getTripById(tenantId, id);
        if (driverId != null && !driverId.equals(trip.getDriverId())) {
            throw new ResourceNotFoundException("Trip not found: " + id);
        }
        if (ownerId != null) {
            boolean ownsVehicle = trip.getVehicle() != null
                && trip.getVehicle().getOwner() != null
                && ownerId.equals(trip.getVehicle().getOwner().getId());
            if (!ownsVehicle) throw new ResourceNotFoundException("Trip not found: " + id);
        }
        return trip;
    }

    public Trip getTripById(String tenantId, String id) {
        return tripRepository.findById(id)
            .filter(t -> t.getTenantId().equals(tenantId))
            .orElseThrow(() -> new ResourceNotFoundException("Trip not found: " + id));
    }

    @Transactional
    public Trip createTrip(String tenantId, String userId, CreateTripRequest req) {
        long count = tripRepository.countByTenantId(tenantId) + 1;
        String tripCode = String.format("TRP-%04d", count);

        Trip trip = new Trip();
        trip.setTenantId(tenantId);
        trip.setTripCode(tripCode);
        trip.setRequesterUserId(userId);
        trip.setPurpose(req.getPurpose());
        trip.setSource(req.getSource());
        trip.setDestination(req.getDestination());
        trip.setPickupAt(req.getPickupAt());
        trip.setReturnAt(req.getReturnAt());
        trip.setRequiredVehicleType(req.getRequiredVehicleType());
        trip.setRequiredSeats(req.getRequiredSeats() != null ? req.getRequiredSeats() : 1);
        trip.setLoadWeightKg(req.getLoadWeightKg());
        trip.setCostCenter(req.getCostCenter());
        trip.setSourceLat(req.getSourceLat());
        trip.setSourceLng(req.getSourceLng());
        trip.setDestinationLat(req.getDestinationLat());
        trip.setDestinationLng(req.getDestinationLng());
        trip.setState(req.getState());
        trip.setStatus("DRAFT");

        Trip saved = tripRepository.save(trip);

        if (req.getPassengers() != null && !req.getPassengers().isEmpty()) {
            for (PassengerItem p : req.getPassengers()) {
                TripPassenger tp = new TripPassenger(p.getName(), p.getContact(), p.getSeatCount(), p.isRequester(), saved);
                passengerRepository.save(tp);
            }
        }

        auditService.log("trip.create", "POST", "/api/v1/trips", "Trip", saved.getId(), null, saved, 201);
        return saved;
    }

    @Transactional
    public Trip submitTrip(String tenantId, String id, String userId) {
        Trip trip = getTripById(tenantId, id);
        if (!"DRAFT".equals(trip.getStatus())) {
            throw new BadRequestException("Trip can only be submitted from DRAFT status", "INVALID_STATUS");
        }

        ApprovalWorkflow workflow = approvalService.startWorkflow(trip.getTenantId(), "TRIP", trip.getId(), userId);
        trip.setApprovalWorkflowId(workflow.getId());
        trip.setStatus("SUBMITTED");

        Trip saved = tripRepository.save(trip);
        auditService.log("trip.submit", "POST", "/api/v1/trips/" + id + "/submit", "Trip", id, null, saved, 200);
        return saved;
    }

    @Transactional
    public Trip approveTrip(String tenantId, String id, String userId) {
        Trip trip = getTripById(tenantId, id);
        trip.setStatus("APPROVED");
        Trip saved = tripRepository.save(trip);

        notificationService.create(
            trip.getTenantId(),
            trip.getRequesterUserId(),
            "TRIP_APPROVED",
            "Trip " + trip.getTripCode() + " approved",
            "Your trip request from " + trip.getSource() + " to " + trip.getDestination() + " has been approved.",
            "TRIP",
            trip.getId()
        );

        auditService.log("trip.approve", "POST", "/api/v1/trips/" + id + "/approve", "Trip", id, null, saved, 200);
        return saved;
    }

    @Transactional
    public Trip assignTrip(String tenantId, String id, AssignTripRequest req, String userId) {
        Trip trip = getTripById(tenantId, id);
        if (!List.of("APPROVED", "ASSIGNED").contains(trip.getStatus())) {
            throw new BadRequestException("Trip must be APPROVED before assigning", "INVALID_STATUS");
        }

        Vehicle vehicle = vehicleRepository.findById(req.getVehicleId())
            .orElseThrow(() -> new BadRequestException("Vehicle not found: " + req.getVehicleId()));
        Driver driver = driverRepository.findById(req.getDriverId())
            .orElseThrow(() -> new BadRequestException("Driver not found: " + req.getDriverId()));

        trip.setVehicleId(vehicle.getId());
        trip.setVehicle(vehicle);
        trip.setDriverId(driver.getId());
        trip.setDriver(driver);
        trip.setStatus("ASSIGNED");

        TripAssignment assignment = new TripAssignment(trip, driver.getId(), vehicle.getId(), userId);
        assignment.setReason(req.getReason());
        assignmentRepository.save(assignment);

        Trip saved = tripRepository.save(trip);

        notificationService.create(
            trip.getTenantId(),
            trip.getRequesterUserId(),
            "TRIP_ASSIGNED",
            "Vehicle & Driver assigned for Trip " + trip.getTripCode(),
            "Vehicle: " + vehicle.getRegistrationNumber() + ", Driver: " + driver.getFullName(),
            "TRIP",
            trip.getId()
        );

        auditService.log("trip.assign", "POST", "/api/v1/trips/" + id + "/assign", "Trip", id, null, saved, 200);
        return saved;
    }

    @Transactional
    public Trip startTrip(String tenantId, String id, StartTripRequest req) {
        Trip trip = getTripById(tenantId, id);
        if (!"ASSIGNED".equals(trip.getStatus())) {
            throw new BadRequestException("Trip must be in ASSIGNED status to start", "INVALID_STATUS");
        }

        if (req.getStartOdometer() != null) {
            trip.setStartOdometer(req.getStartOdometer());
        }

        trip.setStatus("IN_PROGRESS");

        if (trip.getVehicleId() != null) {
            vehicleRepository.findById(trip.getVehicleId()).ifPresent(v -> {
                v.setStatus("IN_TRIP");
                if (req.getStartOdometer() != null) v.setCurrentOdometer(req.getStartOdometer());
                vehicleRepository.save(v);
            });
        }
        if (trip.getDriverId() != null) {
            driverRepository.findById(trip.getDriverId()).ifPresent(d -> {
                d.setStatus("ON_TRIP");
                driverRepository.save(d);
            });
        }

        Trip saved = tripRepository.save(trip);
        auditService.log("trip.start", "POST", "/api/v1/trips/" + id + "/start", "Trip", id, null, saved, 200);
        return saved;
    }

    @Transactional
    public Trip completeTrip(String tenantId, String id, CompleteTripRequest req) {
        Trip trip = getTripById(tenantId, id);
        if (!"IN_PROGRESS".equals(trip.getStatus())) {
            throw new BadRequestException("Trip must be IN_PROGRESS to complete", "INVALID_STATUS");
        }

        if (req.getEndOdometer() != null) {
            trip.setEndOdometer(req.getEndOdometer());
            if (trip.getStartOdometer() != null && req.getEndOdometer() >= trip.getStartOdometer()) {
                trip.setDistanceKm(BigDecimal.valueOf(req.getEndOdometer() - trip.getStartOdometer()));
            }
        }
        if (req.getDistanceKm() != null) {
            trip.setDistanceKm(req.getDistanceKm());
        }

        trip.setStatus("COMPLETED");

        if (trip.getVehicleId() != null) {
            vehicleRepository.findById(trip.getVehicleId()).ifPresent(v -> {
                v.setStatus("AVAILABLE");
                if (req.getEndOdometer() != null) v.setCurrentOdometer(req.getEndOdometer());
                vehicleRepository.save(v);
            });
        }
        if (trip.getDriverId() != null) {
            driverRepository.findById(trip.getDriverId()).ifPresent(d -> {
                d.setStatus("AVAILABLE");
                driverRepository.save(d);
            });
        }

        Trip saved = tripRepository.save(trip);
        auditService.log("trip.complete", "POST", "/api/v1/trips/" + id + "/complete", "Trip", id, null, saved, 200);
        return saved;
    }

    @Transactional
    public Trip closeTrip(String tenantId, String id) {
        Trip trip = getTripById(tenantId, id);
        if (!"COMPLETED".equals(trip.getStatus())) {
            throw new BadRequestException("Trip must be COMPLETED to close", "INVALID_STATUS");
        }

        trip.setStatus("CLOSED");
        Trip saved = tripRepository.save(trip);
        auditService.log("trip.close", "POST", "/api/v1/trips/" + id + "/close", "Trip", id, null, saved, 200);
        return saved;
    }

    @Transactional
    public Trip cancelTrip(String tenantId, String id, CancelTripRequest req) {
        Trip trip = getTripById(tenantId, id);
        if (List.of("COMPLETED", "CLOSED", "CANCELLED").contains(trip.getStatus())) {
            throw new BadRequestException("Cannot cancel trip in status: " + trip.getStatus(), "INVALID_STATUS");
        }

        trip.setStatus("CANCELLED");
        trip.setCancelReason(req.getReason());

        if (trip.getVehicleId() != null) {
            vehicleRepository.findById(trip.getVehicleId()).ifPresent(v -> {
                if ("IN_TRIP".equals(v.getStatus())) v.setStatus("AVAILABLE");
                vehicleRepository.save(v);
            });
        }
        if (trip.getDriverId() != null) {
            driverRepository.findById(trip.getDriverId()).ifPresent(d -> {
                if ("ON_TRIP".equals(d.getStatus())) d.setStatus("AVAILABLE");
                driverRepository.save(d);
            });
        }

        Trip saved = tripRepository.save(trip);
        auditService.log("trip.cancel", "POST", "/api/v1/trips/" + id + "/cancel", "Trip", id, null, saved, 200);
        return saved;
    }
}
