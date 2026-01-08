package com.CM2307.studentrentals.repository;


import com.CM2307.studentrentals.model.Property;
import com.CM2307.studentrentals.model.Room;
import com.CM2307.studentrentals.model.RoomSearchResult;
import com.CM2307.studentrentals.model.RoomType;

import java.util.*;

public final class InMemoryPropertyRepository implements PropertyRepository, RoomSearchDataSource {
    private final Map<String, Property> byId = new HashMap<>();
    private final Map<String, List<Property>> byOwnerId = new HashMap<>();

    // Search indexes (for FR-09/10/11 efficiency)
    private final List<RoomSearchResult> allRooms = new ArrayList<>();
    private final Map<String, List<RoomSearchResult>> roomsByArea = new HashMap<>();
    private final Map<RoomType, List<RoomSearchResult>> roomsByType = new HashMap<>();
    private final Map<String, List<RoomSearchResult>> roomsByPropertyId = new HashMap<>();

    @Override
    public void save(Property property) {
        Objects.requireNonNull(property, "property");

        byId.put(property.getId(), property);

        List<Property> ownersProps = byOwnerId.computeIfAbsent(property.getOwnerId(), k -> new ArrayList<>());
        boolean exists = false;
        for (Property p : ownersProps) {
            if (p.getId().equals(property.getId())) { exists = true; break; }
        }
        if (!exists) ownersProps.add(property);

        // Reindex this property to keep search data fresh
        removeFromIndex(property.getId());
        addToIndex(property);
    }

    @Override
    public Optional<Property> findById(String propertyId) {
        if (propertyId == null) return Optional.empty();
        return Optional.ofNullable(byId.get(propertyId));
    }

    @Override
    public List<Property> findByOwnerId(String ownerId) {
        if (ownerId == null) return List.of();
        List<Property> list = byOwnerId.get(ownerId);
        if (list == null) return List.of();
        return Collections.unmodifiableList(list);
    }

    @Override
    public List<Property> findAll() {
        return List.copyOf(byId.values());
    }

    @Override
    public boolean deleteById(String propertyId) {
        if (propertyId == null) return false;

        Property removed = byId.remove(propertyId);
        if (removed == null) return false;

        List<Property> ownersProps = byOwnerId.get(removed.getOwnerId());
        if (ownersProps != null) {
            ownersProps.removeIf(p -> p.getId().equals(propertyId));
            if (ownersProps.isEmpty()) byOwnerId.remove(removed.getOwnerId());
        }

        removeFromIndex(propertyId);
        return true;
    }

    // ---- RoomSearchDataSource ----

    @Override
    public List<RoomSearchResult> getAllRooms() {
        return Collections.unmodifiableList(allRooms);
    }

    @Override
    public List<RoomSearchResult> getRoomsByArea(String area) {
        if (area == null || area.trim().isEmpty()) return List.of();
        String key = area.trim().toLowerCase();
        return Collections.unmodifiableList(roomsByArea.getOrDefault(key, List.of()));
    }

    @Override
    public List<RoomSearchResult> getRoomsByType(RoomType roomType) {
        if (roomType == null) return List.of();
        return Collections.unmodifiableList(roomsByType.getOrDefault(roomType, List.of()));
    }

    //  Index maintenance
    private void addToIndex(Property property) {
        String propId = property.getId();
        String areaKey = property.getArea().trim().toLowerCase();

        List<RoomSearchResult> entriesForThisProperty = new ArrayList<>();
        for (Room r : property.getRooms()) {
            RoomSearchResult entry = new RoomSearchResult(property, r);
            entriesForThisProperty.add(entry);

            allRooms.add(entry);
            roomsByArea.computeIfAbsent(areaKey, k -> new ArrayList<>()).add(entry);
            roomsByType.computeIfAbsent(r.getRoomType(), k -> new ArrayList<>()).add(entry);
        }
        roomsByPropertyId.put(propId, entriesForThisProperty);
    }

    private void removeFromIndex(String propertyId) {
        List<RoomSearchResult> propEntries = roomsByPropertyId.remove(propertyId);
        if (propEntries == null || propEntries.isEmpty()) return;

        allRooms.removeIf(propEntries::contains);

        for (List<RoomSearchResult> list : roomsByArea.values()) {
            list.removeIf(propEntries::contains);
        }
        for (List<RoomSearchResult> list : roomsByType.values()) {
            list.removeIf(propEntries::contains);
        }

        roomsByArea.entrySet().removeIf(e -> e.getValue().isEmpty());
        roomsByType.entrySet().removeIf(e -> e.getValue().isEmpty());
    }
}
