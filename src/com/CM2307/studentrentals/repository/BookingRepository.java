package com.CM2307.studentrentals.repository;



import com.CM2307.studentrentals.model.Booking;
import com.CM2307.studentrentals.model.BookingStatus;
import com.CM2307.studentrentals.model.DateRange;

import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    void save(Booking booking);
    Optional<Booking> findById(String bookingId);

    // FR-13: homeowner views REQUESTED bookings
    List<Booking> findByHomeownerIdAndStatus(String homeownerId, BookingStatus status);

    // FR-14: prevent double booking (accepted overlap)
    boolean hasAcceptedOverlap(String roomId, DateRange period);
}
