package com.CM2307.studentrentals.model;



import java.time.LocalDate;
import java.util.*;

public final class AvailabilitySchedule {
    private final List<DateRange> available; // merged, sorted

    public AvailabilitySchedule(List<DateRange> ranges) {
        this.available = normalize(ranges);
    }

    public static AvailabilitySchedule single(LocalDate start, LocalDate end) {
        return new AvailabilitySchedule(List.of(new DateRange(start, end)));
    }

    public List<DateRange> getRanges() {
        return Collections.unmodifiableList(available);
    }

    public boolean covers(DateRange requested) {
        Objects.requireNonNull(requested);
        for (DateRange r : available) {
            if (r.covers(requested)) return true;
        }
        return false;
    }

    // FR-14: remove accepted booking period from availability (split if needed)
    public AvailabilitySchedule block(DateRange requested) {
        Objects.requireNonNull(requested);

        if (!covers(requested)) {
            throw new IllegalArgumentException("Requested period is not available: " + requested);
        }

        List<DateRange> next = new ArrayList<>();
        for (DateRange r : available) {
            if (!r.overlaps(requested)) {
                next.add(r);
                continue;
            }

            if (r.getStart().isBefore(requested.getStart())) {
                next.add(new DateRange(r.getStart(), requested.getStart().minusDays(1)));
            }
            if (r.getEnd().isAfter(requested.getEnd())) {
                next.add(new DateRange(requested.getEnd().plusDays(1), r.getEnd()));
            }
        }
        return new AvailabilitySchedule(next);
    }

    // FR-16: restore period when cancelling accepted booking (prototype behavior)
    public AvailabilitySchedule free(DateRange period) {
        Objects.requireNonNull(period);
        List<DateRange> next = new ArrayList<>(available);
        next.add(period);
        return new AvailabilitySchedule(next);
    }

    @Override
    public String toString() {
        return available.toString();
    }

    private static List<DateRange> normalize(List<DateRange> ranges) {
        List<DateRange> list = new ArrayList<>();
        for (DateRange r : ranges) if (r != null) list.add(r);

        list.sort(Comparator.comparing(DateRange::getStart));

        List<DateRange> merged = new ArrayList<>();
        for (DateRange r : list) {
            if (merged.isEmpty()) {
                merged.add(r);
                continue;
            }
            DateRange last = merged.get(merged.size() - 1);
            if (last.overlapsOrAdjacent(r)) {
                merged.set(merged.size() - 1, last.merge(r));
            } else {
                merged.add(r);
            }
        }
        return merged;
    }
}

