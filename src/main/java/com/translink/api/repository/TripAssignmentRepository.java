package com.translink.api.repository;

import com.translink.api.model.TripAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripAssignmentRepository extends JpaRepository<TripAssignment, String> {
    List<TripAssignment> findByTripId(String tripId);
}
