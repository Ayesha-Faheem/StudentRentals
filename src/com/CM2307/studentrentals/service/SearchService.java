package com.CM2307.studentrentals.service;


import com.CM2307.studentrentals.model.*;
import com.CM2307.studentrentals.repository.RoomSearchDataSource;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class SearchService {
    private final RoomSearchDataSource dataSource;

    public SearchService(RoomSearchDataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource must not be null");
    }

    // FR-09/10/11
    public List<RoomSearchResult> search(SearchCriteria c) {
        Objects.requireNonNull(c, "criteria");

        // Efficient candidate selection (bucket first)
        List<RoomSearchResult> candidates = chooseCandidates(c);

        // Filter remaining conditions
        List<RoomSearchResult> results = new ArrayList<>();
        for (RoomSearchResult r : candidates) {
            if (matches(r, c)) results.add(r);
        }
        return results;
    }

    private List<RoomSearchResult> chooseCandidates(SearchCriteria c) {
        if (c.getArea() != null) {
            return dataSource.getRoomsByArea(c.getArea());
        }
        if (c.getRoomType() != null) {
            return dataSource.getRoomsByType(c.getRoomType());
        }
        return dataSource.getAllRooms();
    }

    private boolean matches(RoomSearchResult result, SearchCriteria c) {
        Property p = result.getProperty();
        Room room = result.getRoom();

        // Area
        if (c.getArea() != null) {
            String wanted = c.getArea().trim().toLowerCase();
            String actual = p.getArea().trim().toLowerCase();
            if (!actual.equals(wanted)) return false;
        }

        // Room type
        if (c.getRoomType() != null && room.getRoomType() != c.getRoomType()) return false;

        // Price range (whole pounds)
        int rentPounds = room.getMonthlyRent().getAmountInPennies() / 100;
        Integer min = c.getMinRentPounds();
        Integer max = c.getMaxRentPounds();
        if (min != null && rentPounds < min) return false;
        if (max != null && rentPounds > max) return false;

        // Availability dates: room availability must cover required stay
        LocalDate moveIn = c.getMoveIn();
        LocalDate moveOut = c.getMoveOut();
       if (moveIn != null && moveOut != null) {
            if (moveOut.isBefore(moveIn)) {
                throw new IllegalArgumentException("Move-out cannot be before move-in.");
    }
        DateRange required = new DateRange(moveIn, moveOut);
        if (!room.getAvailability().covers(required)) return false;
}
        return true;
    }
}

