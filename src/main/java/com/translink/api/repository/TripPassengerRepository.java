package com.translink.api.repository;

import com.translink.api.model.TripPassenger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripPassengerRepository extends JpaRepository<TripPassenger, String> {
    List<TripPassenger> findByTripId(String tripId);
}
