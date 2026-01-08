package com.CM2307.studentrentals.model;



public final class RoomSearchResult {
    private final Property property;
    private final Room room;

    public RoomSearchResult(Property property, Room room) {
        if (property == null) throw new IllegalArgumentException("property cannot be null");
        if (room == null) throw new IllegalArgumentException("room cannot be null");
        this.property = property;
        this.room = room;
    }

    public Property getProperty() { return property; }
    public Room getRoom() { return room; }
}
