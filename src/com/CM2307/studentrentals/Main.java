package com.CM2307.studentrentals;

import com.CM2307.studentrentals.factory.DefaultUserFactory;
import com.CM2307.studentrentals.factory.UserFactory;
import com.CM2307.studentrentals.model.*;
import com.CM2307.studentrentals.repository.*;
import com.CM2307.studentrentals.service.BookingService;
import com.CM2307.studentrentals.service.PropertyService;
import com.CM2307.studentrentals.service.RegistrationService;
import com.CM2307.studentrentals.service.SearchService;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public final class Main {

    public static void main(String[] args) {
        // Repos + services
        UserRepository userRepo = new InMemoryUserRepository();
        UserFactory userFactory = new DefaultUserFactory();
        RegistrationService registrationService = new RegistrationService(userRepo, userFactory);
    
        // IMPORTANT: concrete repo type so it can also act as RoomSearchDataSource
        InMemoryPropertyRepository propertyRepo = new InMemoryPropertyRepository();
        PropertyService propertyService = new PropertyService(propertyRepo);
        BookingRepository bookingRepo = new InMemoryBookingRepository();
        BookingService bookingService = new BookingService(bookingRepo, propertyRepo);

        SearchService searchService = new SearchService(propertyRepo);

        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n=== StudentRentals (Prototype CLI) ===");
                System.out.println("1) Register Student ");
                System.out.println("2) Register Homeowner");
                System.out.println("3) Homeowner: Manage Properties ");
                System.out.println("4) Student: Search Rooms ");
                System.out.println("5) Student: Booking ");
                System.out.println("7) Exit");
                System.out.print("Choose: ");

                String choice = sc.nextLine().trim();
                try {
                    switch (choice) {
                        case "1" -> registerStudent(sc, registrationService);
                        case "2" -> registerHomeowner(sc, registrationService);
                        case "3" -> homeownerMenu(sc, userRepo, propertyService, bookingService);
                        case "4" -> studentSearchMenu(sc, userRepo, searchService);
                        case "5" -> studentBookingMenu(sc, userRepo, searchService, bookingService);
                        case "6" -> { System.out.println("Bye!"); return; }
                        default -> System.out.println("Invalid option.");
                    }
                } catch (IllegalArgumentException ex) {
                    System.out.println("Error: " + ex.getMessage());
                }
            }
        }
    }

    // -------------------------
    // Registration
    // -------------------------

    private static void registerStudent(Scanner sc, RegistrationService reg) {
        System.out.println("\n--- Register Student ---");
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Email: ");
        String email = sc.nextLine();
        System.out.print("Password (prototype only): ");
        String pw = sc.nextLine();
        System.out.print("University name: ");
        String uni = sc.nextLine();
        System.out.print("Student ID: ");
        String sid = sc.nextLine();

        Student s = reg.registerStudent(name, email, pw, uni, sid);
        System.out.println("Registered Student: " + s.getEmail() + " | id=" + s.getId());
    }

    private static void registerHomeowner(Scanner sc, RegistrationService reg) {
        System.out.println("\n--- Register Homeowner ---");
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Email: ");
        String email = sc.nextLine();
        System.out.print("Password (prototype only): ");
        String pw = sc.nextLine();

        Homeowner h = reg.registerHomeowner(name, email, pw);
        System.out.println("Registered Homeowner: " + h.getEmail() + " | id=" + h.getId());
    }

    // -------------------------
    // Homeowner menu
    // -------------------------

    private static void homeownerMenu(Scanner sc, UserRepository userRepo, PropertyService propertyService, BookingService bookingService) {
        System.out.println("\n--- Homeowner selection (simulated login) ---");
        System.out.print("Enter homeowner email: ");
        String email = sc.nextLine().trim().toLowerCase();

        User u = userRepo.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("No user found for email."));
        if (!(u instanceof Homeowner homeowner)) {
            throw new IllegalArgumentException("That email is not a homeowner account.");
        }

        String ownerId = homeowner.getId();
        while (true) {
            System.out.println("\n=== Homeowner Menu (" + homeowner.getEmail() + ") ===");
            System.out.println("1) Add Property (FR-05)");
            System.out.println("2) List My Properties (FR-07)");
            System.out.println("3) Update Property (FR-07)");
            System.out.println("4) Remove Property (FR-07)");
            System.out.println("5) Add Room to Property (FR-06)");
            System.out.println("6) Update Room (FR-07)");
            System.out.println("7) Remove Room (FR-07)");
            System.out.println("8) View Booking Requests (FR-08)");
            System.out.println("9) Decide on Booking Request (FR-13/14)");
            System.out.println("10) Back");
            System.out.print("Choose: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> addProperty(sc, propertyService, ownerId);
                case "2" -> listProperties(propertyService, ownerId);
                case "3" -> updateProperty(sc, propertyService, ownerId);
                case "4" -> removeProperty(sc, propertyService, ownerId);
                case "5" -> addRoom(sc, propertyService, ownerId);
                case "6" -> updateRoom(sc, propertyService, ownerId);
                case "7" -> removeRoom(sc, propertyService, ownerId);
                case "8" -> viewBookingRequests(bookingService, ownerId);
                case "9" -> decideBookingRequest(sc, bookingService, ownerId);
                case "10" -> { return; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    // -------------------------
    // Student search (FR-09/10/11)
    // -------------------------

    private static void studentSearchMenu(Scanner sc, UserRepository userRepo, SearchService searchService) {
        System.out.println("\n--- Student selection (simulated login) ---");
        System.out.print("Enter student email: ");
        String email = sc.nextLine().trim().toLowerCase();

        User u = userRepo.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("No user found for email."));
        if (!(u instanceof Student)) {
            throw new IllegalArgumentException("That email is not a student account.");
        }

        System.out.println("\n--- Search Rooms (FR-09/10/11) ---");
        System.out.print("Area (leave blank for any): ");
        String area = sc.nextLine();

        Integer min = readOptionalInt(sc, "Min rent in pounds (blank for none): ");
        Integer max = readOptionalInt(sc, "Max rent in pounds (blank for none): ");

        LocalDate moveIn = readOptionalDate(sc, "Move-in date YYYY-MM-DD (blank for none): ");
        LocalDate moveOut = readOptionalDate(sc, "Move-out date YYYY-MM-DD (blank for none): ");

        RoomType type = readOptionalRoomType(sc, "Room type SINGLE/DOUBLE (blank for any): ");

        SearchCriteria criteria = new SearchCriteria(area, min, max, moveIn, moveOut, type);
        List<RoomSearchResult> results = searchService.search(criteria);

        if (results.isEmpty()) {
            System.out.println("No matching rooms found.");
            return;
        }

        System.out.println("\nResults:");
        for (int i = 0; i < results.size(); i++) {
            RoomSearchResult r = results.get(i);
            System.out.println((i + 1) + ") " +
                    r.getProperty().getArea() + " | " +
                    r.getProperty().getAddress() + " | " +
                    r.getRoom().getRoomType() + " | rent=" + r.getRoom().getMonthlyRent() +
                    " | availability=" + r.getRoom().getAvailability());
        }

        int choice = readInt(sc, "Select a room number to view details: ", 1, results.size());
        RoomSearchResult selected = results.get(choice - 1);

        System.out.println("\n--- Room Details (FR-11) ---");
        System.out.println("Property area: " + selected.getProperty().getArea());
        System.out.println("Property address: " + selected.getProperty().getAddress());
        System.out.println("Property description: " + selected.getProperty().getDescription());
        System.out.println("Room type: " + selected.getRoom().getRoomType());
        System.out.println("Rent: " + selected.getRoom().getMonthlyRent());
        System.out.println("Amenities: " + selected.getRoom().getAmenities());
        System.out.println("Availability: " + selected.getRoom().getAvailability());
        System.out.println("Photos: " + selected.getRoom().getPhotoRefs());
    }

    private static Integer readOptionalInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = sc.nextLine().trim();
            if (raw.isEmpty()) return null;
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid integer or leave blank.");
            }
        }
    }

    private static LocalDate readOptionalDate(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = sc.nextLine().trim();
            if (raw.isEmpty()) return null;
            try {
                return LocalDate.parse(raw);
            } catch (Exception ex) {
                System.out.println("Invalid date. Use YYYY-MM-DD or leave blank.");
            }
        }
    }

    private static RoomType readOptionalRoomType(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = sc.nextLine().trim();
            if (raw.isEmpty()) return null;
            try {
                return RoomType.valueOf(raw.toUpperCase());
            } catch (IllegalArgumentException ex) {
                System.out.println("Invalid room type. Use SINGLE/DOUBLE or leave blank.");
            }
        }
    }

    // -------------------------
    // Property actions
    // -------------------------

    private static void addProperty(Scanner sc, PropertyService ps, String ownerId) {
        System.out.println("\n--- Add Property ---");
        System.out.print("Area (City/University area): ");
        String area = sc.nextLine();
        System.out.print("Address: ");
        String address = sc.nextLine();
        System.out.print("Description: ");
        String desc = sc.nextLine();

        Property p = ps.addProperty(ownerId, area, address, desc);
        System.out.println("Added property: " + p.getId());
    }

    private static void listProperties(PropertyService ps, String ownerId) {
        List<Property> props = ps.listPropertiesForOwner(ownerId);
        if (props.isEmpty()) {
            System.out.println("\nNo properties yet.");
            return;
        }

        System.out.println("\n--- My Properties ---");
        for (int i = 0; i < props.size(); i++) {
            Property p = props.get(i);
            System.out.println((i + 1) + ") " + p.getArea() + " | " + p.getAddress() + " | " + p.getDescription()
                    + " | rooms=" + p.getRooms().size());
        }
    }

    private static void updateProperty(Scanner sc, PropertyService ps, String ownerId) {
        Property p = pickProperty(sc, ps, ownerId);
        if (p == null) return;

        System.out.println("\n--- Update Property ---");
        System.out.print("New area: ");
        String area = sc.nextLine();
        System.out.print("New address: ");
        String address = sc.nextLine();
        System.out.print("New description: ");
        String desc = sc.nextLine();

        ps.updateProperty(ownerId, p.getId(), area, address, desc);
        System.out.println("Updated property.");
    }

    private static void removeProperty(Scanner sc, PropertyService ps, String ownerId) {
        Property p = pickProperty(sc, ps, ownerId);
        if (p == null) return;

        ps.removeProperty(ownerId, p.getId());
        System.out.println("Removed property.");
    }

    // -------------------------
    // Room actions
    // -------------------------

    private static void addRoom(Scanner sc, PropertyService ps, String ownerId) {
        Property p = pickProperty(sc, ps, ownerId);
        if (p == null) return;

        System.out.println("\n--- Add Room ---");
        Room room = readRoomFromInput(sc);

        ps.addRoomToProperty(ownerId, p.getId(), room);
        System.out.println("Added room: " + room.getId());
    }

    private static void updateRoom(Scanner sc, PropertyService ps, String ownerId) {
        Property p = pickProperty(sc, ps, ownerId);
        if (p == null) return;

        Room existing = pickRoom(sc, p);
        if (existing == null) return;

        System.out.println("\n--- Update Room ---");
        Room updated = readRoomFromInput(sc);

        ps.updateRoom(ownerId, p.getId(), existing.getId(), updated);
        System.out.println("Updated room.");
    }

    private static void removeRoom(Scanner sc, PropertyService ps, String ownerId) {
        Property p = pickProperty(sc, ps, ownerId);
        if (p == null) return;

        Room r = pickRoom(sc, p);
        if (r == null) return;

        ps.removeRoom(ownerId, p.getId(), r.getId());
        System.out.println("Removed room.");
    }

    // -------------------------
    // Helpers: pick property/room
    // -------------------------

    private static Property pickProperty(Scanner sc, PropertyService ps, String ownerId) {
        List<Property> props = ps.listPropertiesForOwner(ownerId);
        if (props.isEmpty()) {
            System.out.println("\nNo properties found. Add one first.");
            return null;
        }

        System.out.println("\nSelect a property:");
        for (int i = 0; i < props.size(); i++) {
            System.out.println((i + 1) + ") " + props.get(i).getArea() + " | " + props.get(i).getAddress());
        }
        int idx = readInt(sc, "Enter number: ", 1, props.size());
        return props.get(idx - 1);
    }

    private static Room pickRoom(Scanner sc, Property p) {
        List<Room> rooms = p.getRooms();
        if (rooms.isEmpty()) {
            System.out.println("\nNo rooms in this property. Add one first.");
            return null;
        }

        System.out.println("\nSelect a room:");
        for (int i = 0; i < rooms.size(); i++) {
            Room r = rooms.get(i);
            System.out.println((i + 1) + ") " + r.getRoomType()
                    + " | rent=" + r.getMonthlyRent()
                    + " | availability=" + r.getAvailability()
                    + " | amenities=" + r.getAmenities());
        }
        int idx = readInt(sc, "Enter number: ", 1, rooms.size());
        return rooms.get(idx - 1);
    }

    // -------------------------
    // Helpers: read a Room (Money/Amenities/DateRange)
    // -------------------------

    private static Room readRoomFromInput(Scanner sc) {
        RoomType type = readRoomType(sc);

        int pounds = readInt(sc, "Monthly rent (whole pounds, e.g. 850): ", 1, 100_000);
        Money rent = Money.gbpFromPounds(pounds);

        Amenities amenities = readAmenities(sc);

        LocalDate start = readDate(sc, "Available from (YYYY-MM-DD): ");
        LocalDate end = readDate(sc, "Available to (YYYY-MM-DD): ");
        AvailabilitySchedule availability = AvailabilitySchedule.single(start, end);

        System.out.print("Photo refs (comma-separated, optional): ");
        String photosRaw = sc.nextLine();
        List<String> photos = parseCommaSeparated(photosRaw);

        return new Room(type, rent, amenities, availability, photos);
    }

    private static RoomType readRoomType(Scanner sc) {
        while (true) {
            System.out.print("Room type (SINGLE/DOUBLE): ");
            String raw = sc.nextLine().trim().toUpperCase();
            try {
                return RoomType.valueOf(raw);
            } catch (IllegalArgumentException ex) {
                System.out.println("Invalid type. Try SINGLE or DOUBLE.");
            }
        }
    }

    private static Amenities readAmenities(Scanner sc) {
        System.out.println("Enter amenities as comma-separated values (e.g., WIFI,DESK,PRIVATE_BATHROOM)");
        System.out.println("Available: " + Arrays.toString(Amenity.values()));
        while (true) {
            System.out.print("Amenities: ");
            String raw = sc.nextLine().trim();
            try {
                Set<Amenity> set = parseAmenities(raw);
                return new Amenities(set);
            } catch (IllegalArgumentException ex) {
                System.out.println("Invalid amenities. Try again.");
            }
        }
    }

    private static Set<Amenity> parseAmenities(String raw) {
        if (raw == null || raw.trim().isEmpty()) throw new IllegalArgumentException("empty amenities");
        String[] parts = raw.split(",");
        EnumSet<Amenity> set = EnumSet.noneOf(Amenity.class);
        for (String p : parts) {
            String token = p.trim().toUpperCase();
            if (!token.isEmpty()) {
                set.add(Amenity.valueOf(token));
            }
        }
        if (set.isEmpty()) throw new IllegalArgumentException("empty amenities");
        return set;
    }
    private static void studentBookingMenu(Scanner sc, UserRepository userRepo, SearchService searchService, BookingService bookingService) {

        System.out.println("\n--- Student selection (simulated login) ---");
        System.out.print("Enter student email: ");
        String email = sc.nextLine().trim().toLowerCase();

        User u = userRepo.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("No user found for email."));
        if (!(u instanceof Student s)) throw new IllegalArgumentException("That email is not a student account.");

        String studentId = s.getId();

        while (true) {
            System.out.println("\n=== Student Booking Menu (" + s.getEmail() + ") ===");
            System.out.println("1) Request booking (FR-12)");
            System.out.println("2) Cancel a booking (FR-16)");
            System.out.println("3) Back");
            System.out.print("Choose: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> requestBookingFlow(sc, searchService, bookingService, studentId);
                case "2" -> cancelBookingFlow(sc, bookingService, studentId);
                case "3" -> { return; }
                default -> System.out.println("Invalid option.");
        }
    }
}

    private static void requestBookingFlow(Scanner sc, SearchService searchService,BookingService bookingService, String studentId) {


        System.out.print("Area (leave blank for any): ");
        String area = sc.nextLine();
        Integer min = readOptionalInt(sc, "Min rent pounds (blank none): ");
        Integer max = readOptionalInt(sc, "Max rent pounds (blank none): ");
        LocalDate moveIn = readOptionalDate(sc, "Move-in YYYY-MM-DD: ");
        LocalDate moveOut = readOptionalDate(sc, "Move-out YYYY-MM-DD: ");
        RoomType type = readOptionalRoomType(sc, "Room type SINGLE/DOUBLE (blank any): ");

        SearchCriteria criteria = new SearchCriteria(area, min, max, moveIn, moveOut, type);
        List<RoomSearchResult> results = searchService.search(criteria);
        if (results.isEmpty()) {
            System.out.println("No matching rooms found.");
            return;
    }

        System.out.println("\nResults:");
        for (int i = 0; i < results.size(); i++) {
            RoomSearchResult r = results.get(i);
            System.out.println((i + 1) + ") " +
                    r.getProperty().getArea() + " | " + r.getProperty().getAddress() +
                    " | " + r.getRoom().getRoomType() +
                    " | rent=" + r.getRoom().getMonthlyRent() +
                    " | available=" + r.getRoom().getAvailability());
    }

        int idx = readInt(sc, "Select a room number to request booking: ", 1, results.size());
        RoomSearchResult chosen = results.get(idx - 1);

        LocalDate start = readDate(sc, "Booking start (YYYY-MM-DD): ");
        LocalDate end = readDate(sc, "Booking end (YYYY-MM-DD): ");

        Booking b = bookingService.requestBooking(
                studentId,
                chosen.getProperty().getId(),
                chosen.getRoom().getId(),
                start, end
    );

        System.out.println("Booking requested. ID=" + b.getId() + " status=" + b.getStatus());
}

    private static void cancelBookingFlow(Scanner sc, BookingService bookingService, String studentId) {
        System.out.print("Enter booking ID to cancel: ");
        String bookingId = sc.nextLine().trim();
        bookingService.cancelBooking(studentId, bookingId);
        System.out.println("Booking cancelled.");
}

    private static void viewBookingRequests(BookingService bookingService, String ownerId) {
        List<Booking> reqs = bookingService.viewRequestsForHomeowner(ownerId);
        if (reqs.isEmpty()) {
            System.out.println("No booking requests.");
            return;
    }
        System.out.println("\n--- Booking requests (FR-13) ---");
        for (Booking b : reqs) {
            System.out.println("ID=" + b.getId() +
                    " | property=" + b.getPropertyId() +
                    " | room=" + b.getRoomId() +
                    " | period=" + b.getPeriod());
    }
}

    private static void decideBookingRequest(Scanner sc, BookingService bookingService, String ownerId) {
        System.out.print("Enter booking ID: ");
        String id = sc.nextLine().trim();
        System.out.print("Accept? (y/n): ");
        String yn = sc.nextLine().trim().toLowerCase();
        boolean accept = yn.equals("y") || yn.equals("yes");
        bookingService.decideRequest(ownerId, id, accept);
        System.out.println("Decision saved.");
}


    // -------------------------
    // Helpers: basic input parsing
    // -------------------------

    private static int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String raw = sc.nextLine().trim();
            try {
                int val = Integer.parseInt(raw);
                if (val < min || val > max) {
                    System.out.println("Enter a number between " + min + " and " + max + ".");
                    continue;
                }
                return val;
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private static LocalDate readDate(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = sc.nextLine().trim();
            try {
                return LocalDate.parse(raw);
            } catch (Exception ex) {
                System.out.println("Invalid date format. Use YYYY-MM-DD.");
            }
        }
    }

    private static List<String> parseCommaSeparated(String raw) {
        if (raw == null || raw.trim().isEmpty()) return List.of();
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }
}
