package com.CM2307.studentrentals.model;


import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Value object to represent a set of amenities.
 */
public final class Amenities {
    private final EnumSet<Amenity> items;

    public Amenities(Set<Amenity> items) {
        if (items == null || items.isEmpty()) {
            // You can decide if empty is allowed; I’m enforcing non-empty for clearer data.
            throw new IllegalArgumentException("amenities must not be empty");
        }
        this.items = EnumSet.copyOf(items);
    }

    public static Amenities of(Amenity... amenities) {
        if (amenities == null || amenities.length == 0) {
            throw new IllegalArgumentException("amenities must not be empty");
        }
        EnumSet<Amenity> set = EnumSet.noneOf(Amenity.class);
        for (Amenity a : amenities) {
            set.add(Objects.requireNonNull(a, "amenity"));
        }
        return new Amenities(set);
    }

    public Set<Amenity> asUnmodifiableSet() {
        return Collections.unmodifiableSet(items);
    }

    public boolean has(Amenity amenity) {
        return items.contains(amenity);
    }

    @Override
    public String toString() {
        return items.toString();
    }
}


