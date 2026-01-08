package com.CM2307.studentrentals.service;


import com.CM2307.studentrentals.model.Property;
import com.CM2307.studentrentals.model.Room;
import com.CM2307.studentrentals.repository.PropertyRepository;

import java.util.List;
import java.util.Objects;

public final class PropertyService {
    private final PropertyRepository properties;

    public PropertyService(PropertyRepository properties) {
        this.properties = Objects.requireNonNull(properties, "properties repository must not be null");
    }

    // FR-05: add a property for a homeowner
    public Property addProperty(String ownerId, String area, String address, String description) {
        Property p = new Property(ownerId, area, address, description);
        properties.save(p);
        return p;
    }

    // FR-07: list properties for homeowner
    public List<Property> listPropertiesForOwner(String ownerId) {
        return properties.findByOwnerId(ownerId);
    }

    // FR-07: update property details
    public void updateProperty(String ownerId, String propertyId, String newArea, String newAddress, String newDescription) {
        Property p = requireOwnedProperty(ownerId, propertyId);
        p.updatePropertyDetails(newArea, newAddress, newDescription);
        properties.save(p);
    }

    // FR-07: remove property
    public void removeProperty(String ownerId, String propertyId) {
        Property p = requireOwnedProperty(ownerId, propertyId);
        properties.deleteById(p.getId());
    }

    // FR-06: add room to property
    public Room addRoomToProperty(String ownerId, String propertyId, Room room) {
        Property p = requireOwnedProperty(ownerId, propertyId);
        p.addRoom(room);
        properties.save(p);
        return room;
    }

    // FR-07: update room details (UPDATED for Money/Amenities/DateRange)
    public void updateRoom(String ownerId, String propertyId, String roomId, Room updatedRoom) {
        Property p = requireOwnedProperty(ownerId, propertyId);

        Room existing = p.findRoomById(roomId);
        if (existing == null) throw new IllegalArgumentException("Room not found: " + roomId);

        existing.updateDetails(
                updatedRoom.getRoomType(),
                updatedRoom.getMonthlyRent(),
                updatedRoom.getAmenities(),
                updatedRoom.getAvailability(),
                updatedRoom.getPhotoRefs()
        );

        properties.save(p);
    }

    // FR-07: remove room
    public void removeRoom(String ownerId, String propertyId, String roomId) {
        Property p = requireOwnedProperty(ownerId, propertyId);
        boolean removed = p.removeRoomById(roomId);
        if (!removed) throw new IllegalArgumentException("Room not found: " + roomId);
        properties.save(p);
    }

    private Property requireOwnedProperty(String ownerId, String propertyId) {
        Property p = properties.findById(propertyId)
                .orElseThrow(() -> new IllegalArgumentException("Property not found: " + propertyId));

        if (!p.getOwnerId().equals(ownerId)) {
            throw new IllegalArgumentException("You do not own this property.");
        }
        return p;
    }
}
