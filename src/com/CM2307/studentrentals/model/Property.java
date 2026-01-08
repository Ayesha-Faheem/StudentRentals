package com.CM2307.studentrentals.model;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public final class Property {
    private final String id;
    private final String ownerId; // Homeowner's User UUID
    private String area;
    private String address;
    private String description;
    private final List<Room> rooms;

    public Property(String ownerId, String area,String address, String description) {
        this.id = UUID.randomUUID().toString();
        this.ownerId = requireNonBlank(ownerId, "ownerId");
        this.area = requireNonBlank(area, "area");
        this.address = requireNonBlank(address, "address");
        this.description = requireNonBlank(description, "description");
        this.rooms = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getOwnerId() { return ownerId; }
    public String getAddress() { return address; }
    public String getDescription() { return description; }
    public String getArea() { return area; }
    public List<Room> getRooms() { return Collections.unmodifiableList(rooms); }

    public void updatePropertyDetails(String area, String address, String description) {
        this.area = requireNonBlank(area, "area");
        this.address = requireNonBlank(address, "address");
        this.description = requireNonBlank(description, "description");
    }

    public void addRoom(Room room) {
        if (room == null) throw new IllegalArgumentException("room cannot be null");
        rooms.add(room);
    }

    public boolean removeRoomById(String roomId) {
        if (roomId == null || roomId.isBlank()) return false;
        return rooms.removeIf(r -> r.getId().equals(roomId));
    }

    public Room findRoomById(String roomId) {
        if (roomId == null || roomId.isBlank()) return null;
        for (Room r : rooms) {
            if (r.getId().equals(roomId)) return r;
        }
        return null;
    }

    private static String requireNonBlank(String s, String field) {
        if (s == null || s.trim().isEmpty()) throw new IllegalArgumentException(field + " cannot be blank");
        return s.trim();
    }
}
