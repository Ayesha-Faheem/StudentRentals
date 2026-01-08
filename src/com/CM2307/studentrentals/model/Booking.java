package com.CM2307.studentrentals.model;



import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public final class Booking {
    private final String id;
    private final String studentId;
    private final String homeownerId;
    private final String propertyId;
    private final String roomId;

    private final DateRange period;
    private BookingStatus status;

    public Booking(String studentId, String homeownerId, String propertyId, String roomId,
                   LocalDate start, LocalDate end) {
        this.id = UUID.randomUUID().toString();
        this.studentId = requireNonBlank(studentId, "studentId");
        this.homeownerId = requireNonBlank(homeownerId, "homeownerId");
        this.propertyId = requireNonBlank(propertyId, "propertyId");
        this.roomId = requireNonBlank(roomId, "roomId");

        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        this.period = new DateRange(start, end);

        this.status = BookingStatus.REQUESTED;
    }

    public String getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getHomeownerId() { return homeownerId; }
    public String getPropertyId() { return propertyId; }
    public String getRoomId() { return roomId; }
    public DateRange getPeriod() { return period; }
    public BookingStatus getStatus() { return status; }

    public void setStatus(BookingStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    private static String requireNonBlank(String s, String field) {
        if (s == null || s.trim().isEmpty()) throw new IllegalArgumentException(field + " cannot be blank");
        return s.trim();
    }
}
