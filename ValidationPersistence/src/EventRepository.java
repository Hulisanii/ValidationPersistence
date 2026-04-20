import java.util.ArrayList;
import java.util.Scanner;

/**
 * EventRepository.java
 * Central data store and coordinator for all event and registration operations.
 *
 * Acts as the single source of truth for the in-memory events list.
 * SearchManager, ValidationHandler, and FileHandler all operate through
 * this class — no other class holds a direct reference to the events list.
 *
 * Responsibilities:
 *   - Create events (staff)
 *   - View all events (staff/student)
 *   - Register student for event (student)
 *   - Cancel student registration (student)
 *   - View student registration status (student)
 *
 * Every operation that can receive bad input calls ValidationHandler methods
 * inside try/catch blocks — the user sees a clear error and is re-prompted,
 * the program never crashes.
 */
public class EventRepository {

    // ── Shared state ─────────────────────────────────────────────────────────
    private ArrayList<Event> events;
    private Scanner          scanner;

    // ── Constructor ──────────────────────────────────────────────────────────
    public EventRepository(ArrayList<Event> events, Scanner scanner) {
        this.events  = events;
        this.scanner = scanner;
    }

    // ── Accessor for SearchManager ────────────────────────────────────────────
    public ArrayList<Event> getEvents() { return events; }

    // ════════════════════════════════════════════════════════════════════════
    //  CREATE EVENT  (staff)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Collects all 6 spec-required fields from staff, validates each field
     * before moving to the next, and creates the event on success.
     *
     * Every validation failure prints the exact error and re-prompts —
     * demonstrating all spec-required validations in action:
     *   - Numeric and unique Event IDs
     *   - Correct date format (dd/mm/yyyy)
     *   - Correct time format (HH:mm)
     *   - Positive maximum participant values
     *   - Non-empty text fields
     *   - Invalid input types
     */
    public void createEvent() {
        System.out.println("\n┌─ Create New Event ─────────────────────────┐");

        // ── Event ID: numeric + unique ────────────────────────────────────────
        int eventId = 0;
        while (true) {
            System.out.print("│  Event ID (unique integer) : ");
            String input = scanner.nextLine();
            try {
                eventId = ValidationHandler.validateEventIdFormat(input);       // numeric check
                ValidationHandler.validateEventIdUnique(eventId, events);       // uniqueness check
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("│  " + e.getMessage());
            }
        }

        // ── Event Name: non-empty ─────────────────────────────────────────────
        String eventName = "";
        while (true) {
            System.out.print("│  Event Name                : ");
            eventName = scanner.nextLine();
            try {
                ValidationHandler.requireNonEmpty(eventName, "Event name");
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("│  " + e.getMessage());
            }
        }

        // ── Event Date: dd/mm/yyyy format ─────────────────────────────────────
        String eventDate = "";
        while (true) {
            System.out.print("│  Event Date (dd/mm/yyyy)   : ");
            eventDate = scanner.nextLine();
            try {
                ValidationHandler.validateDate(eventDate);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("│  " + e.getMessage());
            }
        }

        // ── Event Time: HH:mm format ──────────────────────────────────────────
        String eventTime = "";
        while (true) {
            System.out.print("│  Event Time (HH:mm)        : ");
            eventTime = scanner.nextLine();
            try {
                ValidationHandler.validateTime(eventTime);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("│  " + e.getMessage());
            }
        }

        // ── Location: non-empty ───────────────────────────────────────────────
        String location = "";
        while (true) {
            System.out.print("│  Location                  : ");
            location = scanner.nextLine();
            try {
                ValidationHandler.requireNonEmpty(location, "Location");
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("│  " + e.getMessage());
            }
        }

        // ── Max Participants: positive integer ────────────────────────────────
        int maxParticipants = 0;
        while (true) {
            System.out.print("│  Maximum Participants      : ");
            try {
                maxParticipants = ValidationHandler.validateMaxParticipants(
                        scanner.nextLine());
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("│  " + e.getMessage());
            }
        }

        // ── Build, store, persist ─────────────────────────────────────────────
        Event newEvent = new Event(
                eventId, eventName.trim(), eventDate.trim(),
                eventTime.trim(), location.trim(), maxParticipants);
        events.add(newEvent);
        FileHandler.saveAll(events);

        System.out.println("└────────────────────────────────────────────┘");
        System.out.println("  ✓ Event '" + eventName.trim()
                + "' (ID: " + eventId + ") created and saved.");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  VIEW ALL EVENTS
    // ════════════════════════════════════════════════════════════════════════

    /** Displays a summary table of every event with registered and waitlist counts. */
    public void viewAllEvents() {
        System.out.println("\n  ┌──────┬────────────────────────────┬────────────┬───────┬──────────────────┬────────┬──────┐");
        System.out.println("  │  ID  │ Name                       │ Date       │ Time  │ Location         │ Reg    │  WL  │");
        System.out.println("  ├──────┼────────────────────────────┼────────────┼───────┼──────────────────┼────────┼──────┤");

        if (events.isEmpty()) {
            System.out.println("  │  No events found.                                                                      │");
        } else {
            for (Event e : events) {
                e.printSummary();
            }
        }
        System.out.println("  └──────┴────────────────────────────┴────────────┴───────┴──────────────────┴────────┴──────┘");
        System.out.println("  Total: " + events.size() + " event(s).");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  REGISTER FOR EVENT  (student)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Registers a student for an event by Event ID.
     *
     * Error handling demonstrated:
     *   - Invalid input types  (non-numeric event ID)
     *   - Non-existent events  (ID not in repository)
     *   - Duplicate registrations (already registered or waitlisted)
     *
     * @param studentId  the logged-in student's ID
     */
    public void registerForEvent(String studentId) {
        System.out.println("\n┌─ Register for Event ────────────────────────┐");
        viewAllEvents();

        System.out.print("\n│  Enter Event ID to register for: ");
        String input = scanner.nextLine();

        // ── Validate: numeric ID (covers "invalid input types") ───────────────
        int eventId;
        try {
            eventId = ValidationHandler.validateEventIdFormat(input);
        } catch (IllegalArgumentException e) {
            System.out.println("│  " + e.getMessage());
            System.out.println("└────────────────────────────────────────────┘");
            return;
        }

        // ── Validate: event must exist (covers "non-existent events") ─────────
        Event event;
        try {
            event = ValidationHandler.validateEventExists(eventId, events);
        } catch (IllegalArgumentException e) {
            System.out.println("│  " + e.getMessage());
            System.out.println("└────────────────────────────────────────────┘");
            return;
        }

        // ── Guard: cancelled event ────────────────────────────────────────────
        if (event.isCancelled()) {
            System.out.println("│  ✗ '" + event.getEventName()
                    + "' is cancelled and not open for registration.");
            System.out.println("└────────────────────────────────────────────┘");
            return;
        }

        // ── Validate: no duplicate registrations ──────────────────────────────
        try {
            ValidationHandler.validateNotDuplicate(event, studentId);
        } catch (IllegalArgumentException e) {
            System.out.println("│  " + e.getMessage());
            System.out.println("└────────────────────────────────────────────┘");
            return;
        }

        // ── Register or waitlist ──────────────────────────────────────────────
        if (event.hasSpace()) {
            event.addRegistered(studentId);
            FileHandler.saveAll(events);
            System.out.println("│  ✓ REGISTERED for '" + event.getEventName() + "'.");
            System.out.println("│    " + event.getEventDate()
                    + " at " + event.getEventTime()
                    + " | " + event.getLocation());
        } else {
            event.addToWaitlist(studentId);
            FileHandler.saveAll(events);
            System.out.println("│  ⚠ Event full. Added to WAITLIST for '"
                    + event.getEventName() + "'.");
            System.out.println("│    Position: " + event.getWaitlist().size());
        }
        System.out.println("└────────────────────────────────────────────┘");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  CANCEL REGISTRATION  (student)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Cancels a student's registration or waitlist entry.
     * If the student was registered, promotes the first waitlisted student.
     *
     * @param studentId  the logged-in student's ID
     */
    public void cancelRegistration(String studentId) {
        System.out.println("\n┌─ Cancel Registration ───────────────────────┐");

        // Show current registrations
        boolean found = false;
        for (Event e : events) {
            if (e.getRegisteredParticipants().contains(studentId)) {
                System.out.println("│  [REGISTERED]  " + e.getEventName()
                        + " (ID: " + e.getEventId() + ")");
                found = true;
            } else if (e.getWaitlist().contains(studentId)) {
                System.out.println("│  [WAITLISTED]  " + e.getEventName()
                        + " (ID: " + e.getEventId() + ")");
                found = true;
            }
        }

        if (!found) {
            System.out.println("│  You have no current registrations.");
            System.out.println("└────────────────────────────────────────────┘");
            return;
        }

        System.out.print("│\n│  Enter Event ID to cancel: ");
        String input = scanner.nextLine();

        // Validate input type
        int eventId;
        try {
            eventId = ValidationHandler.validateEventIdFormat(input);
        } catch (IllegalArgumentException e) {
            System.out.println("│  " + e.getMessage());
            System.out.println("└────────────────────────────────────────────┘");
            return;
        }

        // Validate event exists
        Event event;
        try {
            event = ValidationHandler.validateEventExists(eventId, events);
        } catch (IllegalArgumentException e) {
            System.out.println("│  " + e.getMessage());
            System.out.println("└────────────────────────────────────────────┘");
            return;
        }

        // Cancel registered
        if (event.getRegisteredParticipants().contains(studentId)) {
            event.removeRegistered(studentId);
            FileHandler.saveAll(events);
            System.out.println("│  ✓ Registration cancelled for '"
                    + event.getEventName() + "'.");
            // Promote from waitlist if anyone is waiting
            if (!event.getWaitlist().isEmpty()) {
                String promoted = event.promoteFromWaitlist();
                event.addRegistered(promoted);
                FileHandler.saveAll(events);
                System.out.println("│");
                System.out.println("│  [SYSTEM] Registration cancelled. Student "
                        + promoted + " has been promoted");
                System.out.println("│           from the waitlist to the event.");
            }
            System.out.println("└────────────────────────────────────────────┘");
            return;
        }

        // Cancel waitlist entry
        if (event.getWaitlist().contains(studentId)) {
            event.removeFromWaitlist(studentId);
            FileHandler.saveAll(events);
            System.out.println("│  ✓ Removed from waitlist for '"
                    + event.getEventName() + "'.");
            System.out.println("└────────────────────────────────────────────┘");
            return;
        }

        // Not involved with this event
        System.out.println("│  ✗ You are not registered or waitlisted for '"
                + event.getEventName() + "'.");
        System.out.println("└────────────────────────────────────────────┘");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  VIEW MY STATUS  (student)
    // ════════════════════════════════════════════════════════════════════════

    /** Shows the student their current registration and waitlist statuses. */
    public void viewMyStatus(String studentId) {
        System.out.println("\n┌─ My Registration Status ────────────────────┐");
        boolean found = false;

        for (Event e : events) {
            if (e.getRegisteredParticipants().contains(studentId)) {
                System.out.printf("│  [REGISTERED]  %-27s (ID: %d)%n",
                        e.getEventName(), e.getEventId());
                System.out.printf("│               %s at %s | %s%n",
                        e.getEventDate(), e.getEventTime(), e.getLocation());
                found = true;
            } else if (e.getWaitlist().contains(studentId)) {
                int pos = 1;
                for (String id : e.getWaitlist()) {
                    if (id.equals(studentId)) break;
                    pos++;
                }
                System.out.printf("│  [WAITLISTED — Pos %d]  %-20s (ID: %d)%n",
                        pos, e.getEventName(), e.getEventId());
                found = true;
            }
        }

        if (!found) {
            System.out.println("│  No current registrations or waitlist entries.");
        }
        System.out.println("└────────────────────────────────────────────┘");
    }
}