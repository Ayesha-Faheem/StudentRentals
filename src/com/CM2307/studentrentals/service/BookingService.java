package com.CM2307.studentrentals.service;


import com.CM2307.studentrentals.model.*;
import com.CM2307.studentrentals.repository.BookingRepository;
import com.CM2307.studentrentals.repository.PropertyRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public final class BookingService {
    private final BookingRepository bookings;
    private final PropertyRepository properties;

    public BookingService(BookingRepository bookings, PropertyRepository properties) {
        this.bookings = Objects.requireNonNull(bookings);
        this.properties = Objects.requireNonNull(properties);
    }

    // FR-12: student requests booking
    public Booking requestBooking(String studentId, String propertyId, String roomId,
                                  LocalDate start, LocalDate end) {

        Property p = properties.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Property not found: " + propertyId));

        Room r = p.findRoomById(roomId);
        if (r == null) throw new IllegalArgumentException("Room not found: " + roomId);

        DateRange requested = new DateRange(start, end);

        if (!r.getAvailability().covers(requested)) {
            throw new IllegalArgumentException("Room not available for requested period.");
        }

        // FR-14: prevent double booking
        if (bookings.hasAcceptedOverlap(roomId, requested)) {
            throw new IllegalArgumentException("Room already booked for overlapping period.");
        }

        Booking b = new Booking(studentId, p.getOwnerId(), p.getId(), r.getId(), start, end);
        bookings.save(b);
        return b;
    }

    // FR-13: homeowner views booking requests
    public List<Booking> viewRequestsForHomeowner(String homeownerId) {
        return bookings.findByHomeownerIdAndStatus(homeownerId, BookingStatus.REQUESTED);
    }

    // FR-13 + FR-14: homeowner accepts/rejects; accept blocks availability
    public void decideRequest(String homeownerId, String bookingId, boolean accept) {
        Booking b = bookings.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        if (!b.getHomeownerId().equals(homeownerId)) {
            throw new IllegalArgumentException("Not your booking request.");
        }
        if (b.getStatus() != BookingStatus.REQUESTED) {
            throw new IllegalArgumentException("Only REQUESTED bookings can be decided.");
        }

        if (!accept) {
            b.setStatus(BookingStatus.REJECTED);
            bookings.save(b);
            return;
        }

        // re-check overlap at decision time
        if (bookings.hasAcceptedOverlap(b.getRoomId(), b.getPeriod())) {
            throw new IllegalArgumentException("Room already booked for overlapping period.");
        }

        Property p = properties.findById(b.getPropertyId())
                .orElseThrow(() -> new IllegalArgumentException("Property not found: " + b.getPropertyId()));

        Room r = p.findRoomById(b.getRoomId());
        if (r == null) throw new IllegalArgumentException("Room not found: " + b.getRoomId());

        // FR-14: block out accepted booking dates
        AvailabilitySchedule updated = r.getAvailability().block(b.getPeriod());
        r.updateDetails(r.getRoomType(), r.getMonthlyRent(), r.getAmenities(), updated, r.getPhotoRefs());
        properties.save(p);

        b.setStatus(BookingStatus.ACCEPTED);
        bookings.save(b);
    }

    // FR-16: cancel booking (prototype rule)
    public void cancelBooking(String studentId, String bookingId) {
        Booking b = bookings.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        if (!b.getStudentId().equals(studentId)) {
            throw new IllegalArgumentException("Not your booking.");
        }
        if (b.getStatus() == BookingStatus.REJECTED || b.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("This booking cannot be cancelled.");
        }

        // restore availability if it was accepted
        if (b.getStatus() == BookingStatus.ACCEPTED) {
            Property p = properties.findById(b.getPropertyId())
                    .orElseThrow(() -> new IllegalArgumentException("Property not found: " + b.getPropertyId()));
            Room r = p.findRoomById(b.getRoomId());
            if (r == null) throw new IllegalArgumentException("Room not found: " + b.getRoomId());

            AvailabilitySchedule restored = r.getAvailability().free(b.getPeriod());
            r.updateDetails(r.getRoomType(), r.getMonthlyRent(), r.getAmenities(), restored, r.getPhotoRefs());
            properties.save(p);
        }

        b.setStatus(BookingStatus.CANCELLED);
        bookings.save(b);
    }
}

