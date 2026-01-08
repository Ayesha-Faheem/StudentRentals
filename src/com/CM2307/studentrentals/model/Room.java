package com.CM2307.studentrentals.model;


import java.util.*;

public final class Room {
    private final String id;
    private RoomType roomType;
    private Money monthlyRent;
    private Amenities amenities;

    private AvailabilitySchedule availability; // CHANGED
    private final List<String> photoRefs;

    public Room(RoomType roomType, Money monthlyRent, Amenities amenities,
                AvailabilitySchedule availability, List<String> photoRefs) {
        this.id = UUID.randomUUID().toString();
        this.roomType = Objects.requireNonNull(roomType);
        this.monthlyRent = Objects.requireNonNull(monthlyRent);
        this.amenities = Objects.requireNonNull(amenities);
        this.availability = Objects.requireNonNull(availability);

        this.photoRefs = new ArrayList<>();
        if (photoRefs != null) this.photoRefs.addAll(photoRefs);
    }

    public String getId() { return id; }
    public RoomType getRoomType() { return roomType; }
    public Money getMonthlyRent() { return monthlyRent; }
    public Amenities getAmenities() { return amenities; }

    public AvailabilitySchedule getAvailability() { return availability; } // CHANGED
    public List<String> getPhotoRefs() { return Collections.unmodifiableList(photoRefs); }

    public void updateDetails(RoomType roomType, Money monthlyRent, Amenities amenities,
                              AvailabilitySchedule availability, List<String> photoRefs) {
        this.roomType = Objects.requireNonNull(roomType);
        this.monthlyRent = Objects.requireNonNull(monthlyRent);
        this.amenities = Objects.requireNonNull(amenities);
        this.availability = Objects.requireNonNull(availability);

        this.photoRefs.clear();
        if (photoRefs != null) this.photoRefs.addAll(photoRefs);
    }


   
}
