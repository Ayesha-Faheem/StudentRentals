package com.CM2307.studentrentals.repository;


import com.CM2307.studentrentals.model.*;

import java.util.*;

public final class InMemoryBookingRepository implements BookingRepository {

    private final Map<String, Booking> byId = new HashMap<>();
    private final Map<String, List<Booking>> requestedByHomeowner = new HashMap<>();
    private final Map<String, List<Booking>> acceptedByRoom = new HashMap<>();

    @Override
    public void save(Booking booking) {
        Objects.requireNonNull(booking);
        byId.put(booking.getId(), booking);

        // maintain requested index
        requestedByHomeowner.values().forEach(list -> list.removeIf(b -> b.getId().equals(booking.getId())));
        if (booking.getStatus() == BookingStatus.REQUESTED) {
            requestedByHomeowner
                    .computeIfAbsent(booking.getHomeownerId(), k -> new ArrayList<>())
                    .add(booking);
        }

        // maintain accepted index
        acceptedByRoom.values().forEach(list -> list.removeIf(b -> b.getId().equals(booking.getId())));
        if (booking.getStatus() == BookingStatus.ACCEPTED) {
            acceptedByRoom
                    .computeIfAbsent(booking.getRoomId(), k -> new ArrayList<>())
                    .add(booking);
        }
    }

    @Override
    public Optional<Booking> findById(String bookingId) {
        if (bookingId == null) return Optional.empty();
        return Optional.ofNullable(byId.get(bookingId));
    }

    @Override
    public List<Booking> findByHomeownerIdAndStatus(String homeownerId, BookingStatus status) {
        if (status != BookingStatus.REQUESTED) return List.of();
        return List.copyOf(requestedByHomeowner.getOrDefault(homeownerId, List.of()));
    }

    @Override
    public boolean hasAcceptedOverlap(String roomId, DateRange period) {
        List<Booking> list = acceptedByRoom.getOrDefault(roomId, List.of());
        for (Booking b : list) {
            if (b.getPeriod().overlaps(period)) return true;
        }
        return false;
    }
}

