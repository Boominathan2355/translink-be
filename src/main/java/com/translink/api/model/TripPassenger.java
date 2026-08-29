package com.translink.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "trip_passengers")
public class TripPassenger {

    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @Column(nullable = false)
    private String name;

    private String contact;
    private int seatCount = 1;
    private boolean isRequester = false;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    public TripPassenger() {}

    public TripPassenger(String name, String contact, int seatCount, boolean isRequester, Trip trip) {
        this.name = name;
        this.contact = contact;
        this.seatCount = seatCount;
        this.isRequester = isRequester;
        this.trip = trip;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public int getSeatCount() { return seatCount; }
    public void setSeatCount(int seatCount) { this.seatCount = seatCount; }

    public boolean isRequester() { return isRequester; }
    public void setRequester(boolean requester) { isRequester = requester; }

    public Trip getTrip() { return trip; }
    public void setTrip(Trip trip) { this.trip = trip; }
}
