package com.CM2307.studentrentals.model;

import java.time.LocalDate;

public final class SearchCriteria {
    private final String area;              // nullable
    private final Integer minRentPounds;    // nullable
    private final Integer maxRentPounds;    // nullable
    private final LocalDate moveIn;         // nullable
    private final LocalDate moveOut;        // nullable
    private final RoomType roomType;        // nullable

    public SearchCriteria(String area,
                          Integer minRentPounds,
                          Integer maxRentPounds,
                          LocalDate moveIn,
                          LocalDate moveOut,
                          RoomType roomType) {
        this.area = (area == null || area.trim().isEmpty()) ? null : area.trim();
        this.minRentPounds = minRentPounds;
        this.maxRentPounds = maxRentPounds;
        this.moveIn = moveIn;
        this.moveOut = moveOut;
        this.roomType = roomType;
    }

    public String getArea() { return area; }
    public Integer getMinRentPounds() { return minRentPounds; }
    public Integer getMaxRentPounds() { return maxRentPounds; }
    public LocalDate getMoveIn() { return moveIn; }
    public LocalDate getMoveOut() { return moveOut; }
    public RoomType getRoomType() { return roomType; }
}

