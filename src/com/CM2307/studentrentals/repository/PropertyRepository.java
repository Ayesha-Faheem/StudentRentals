package com.CM2307.studentrentals.repository;


import com.CM2307.studentrentals.model.Property;

import java.util.List;
import java.util.Optional;

public interface PropertyRepository {
    void save(Property property);
    Optional<Property> findById(String propertyId);
    List<Property> findByOwnerId(String ownerId);
    List<Property> findAll();
    boolean deleteById(String propertyId);
}
