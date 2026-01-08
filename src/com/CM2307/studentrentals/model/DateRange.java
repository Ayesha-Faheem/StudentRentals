package com.CM2307.studentrentals.model;

import java.time.LocalDate;
import java.util.Objects;

public final class DateRange {
    private final LocalDate start;
    private final LocalDate end;

    public DateRange(LocalDate start, LocalDate end) {
        this.start = Objects.requireNonNull(start, "start");
        this.end = Objects.requireNonNull(end, "end");
        if (end.isBefore(start)) throw new IllegalArgumentException("end cannot be before start");
    }

    public LocalDate getStart() { return start; }
    public LocalDate getEnd() { return end; }

    public boolean contains(LocalDate date) {
        Objects.requireNonNull(date, "date");
        return (!date.isBefore(start)) && (!date.isAfter(end));
    }

    public boolean covers(DateRange other) {
        Objects.requireNonNull(other, "other");
        return !other.start.isBefore(this.start) && !other.end.isAfter(this.end);
    }

    public boolean overlaps(DateRange other) {
        Objects.requireNonNull(other, "other");
        return !(other.end.isBefore(this.start) || other.start.isAfter(this.end));
    }

    public boolean overlapsOrAdjacent(DateRange other) {
        Objects.requireNonNull(other, "other");
        return overlaps(other)
                || other.start.equals(this.end.plusDays(1))
                || this.start.equals(other.end.plusDays(1));
    }

    public DateRange merge(DateRange other) {
        if (!overlapsOrAdjacent(other)) throw new IllegalArgumentException("Cannot merge non-overlapping ranges");
        LocalDate newStart = this.start.isBefore(other.start) ? this.start : other.start;
        LocalDate newEnd = this.end.isAfter(other.end) ? this.end : other.end;
        return new DateRange(newStart, newEnd);
    }

    @Override
    public String toString() {
        return start + " to " + end;
    }
}
