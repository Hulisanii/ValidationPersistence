import java.util.ArrayList;
import java.util.regex.Pattern;

/**
 * ValidationHandler.java
 * Centralises ALL validation and exception handling for Section 2.4.
 *
 * Section 2.4 requires the system to validate:
 *   ✓ Numeric and unique Event IDs
 *   ✓ Correct date formats  (dd/mm/yyyy)
 *   ✓ Correct time formats  (HH:mm, 24-hour)
 *   ✓ Positive maximum participant values
 *   ✓ Non-empty text fields
 *
 * And handle gracefully:
 *   ✓ Invalid input types  (e.g. "abc" where a number is expected)
 *   ✓ Non-existent events  (event ID not found in the repository)
 *   ✓ Duplicate registrations (student already registered/waitlisted)
 *
 * All validation methods throw specific, descriptive exceptions.
 * No method ever lets the program crash from bad input — every error
 * is caught and a human-readable message is shown to the user.
 *
 * Design: separate from the other classes so validation logic is
 * never duplicated and can be updated in one place.
 */
public class ValidationHandler {

    // ── Compiled regex patterns ──────────────────────────────────────────────

    /** dd/mm/yyyy — day 01–31, month 01–12, 4-digit year */
    private static final Pattern DATE_PATTERN =
            Pattern.compile("^(0[1-9]|[12]\\d|3[01])/(0[1-9]|1[0-2])/\\d{4}$");

    /** HH:mm — 24-hour, 00:00 to 23:59 */
    private static final Pattern TIME_PATTERN =
            Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d$");

    // ── Private constructor — static utility class only ──────────────────────
    private ValidationHandler() {}

    // ════════════════════════════════════════════════════════════════════════
    //  FIELD VALIDATORS
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Validates that a text field is not null, empty, or whitespace-only.
     *
     * Covers spec requirement: "Non-empty text fields"
     *
     * @param value  raw string to test
     * @param label  field name for the error message (e.g. "Event name")
     * @throws IllegalArgumentException if blank or null
     */
    public static void requireNonEmpty(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "✗ " + label + " cannot be empty. Please enter a value.");
        }
    }

    /**
     * Validates event date against the required dd/mm/yyyy format.
     *
     * Covers spec requirement: "Correct date and time formats"
     * Also covers: "Invalid input types" (non-date string passed here)
     *
     * Valid examples  : 05/11/2025,  01/01/2024
     * Invalid examples: 2025-11-05,  5/1/25,  32/13/2025
     *
     * @throws IllegalArgumentException if format is wrong or field is empty
     */
    public static void validateDate(String date) {
        requireNonEmpty(date, "Event date");
        if (!DATE_PATTERN.matcher(date.trim()).matches()) {
            throw new IllegalArgumentException(
                    "✗ Invalid date format. Required: dd/mm/yyyy " +
                    "(e.g. 05/11/2025). Got: '" + date.trim() + "'.");
        }
    }

    /**
     * Validates event time against the required HH:mm 24-hour format.
     *
     * Covers spec requirement: "Correct date and time formats"
     * Also covers: "Invalid input types"
     *
     * Valid examples  : 09:00, 14:30, 23:59
     * Invalid examples: 9:00,  24:00, 9:5,  14:75
     *
     * @throws IllegalArgumentException if format is wrong or field is empty
     */
    public static void validateTime(String time) {
        requireNonEmpty(time, "Event time");
        if (!TIME_PATTERN.matcher(time.trim()).matches()) {
            throw new IllegalArgumentException(
                    "✗ Invalid time format. Required: HH:mm 24-hour " +
                    "(e.g. 09:00 or 14:30). Got: '" + time.trim() + "'.");
        }
    }

    /**
     * Parses and validates maximum participants — must be a positive integer.
     *
     * Covers spec requirements:
     *   "Positive maximum participant values"
     *   "Invalid input types" (non-numeric input)
     *
     * @param input  raw scanner string
     * @return valid positive int
     * @throws IllegalArgumentException if zero, negative, or non-numeric
     */
    public static int validateMaxParticipants(String input) {
        // Covers: "Invalid input types" — catches non-numeric strings
        int value;
        try {
            value = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "✗ Invalid input: '" + input.trim() + "' is not a number. " +
                    "Maximum participants must be a whole number (e.g. 30).");
        }
        // Covers: "Positive maximum participant values"
        if (value <= 0) {
            throw new IllegalArgumentException(
                    "✗ Maximum participants must be greater than zero. Got: " + value + ".");
        }
        return value;
    }

    /**
     * Parses and validates an Event ID input string.
     *
     * Covers spec requirements:
     *   "Numeric and unique Event IDs" (numeric part — uniqueness checked separately)
     *   "Invalid input types" (non-numeric input)
     *
     * @param input  raw scanner string
     * @return valid positive int ID
     * @throws IllegalArgumentException if not a positive integer
     */
    public static int validateEventIdFormat(String input) {
        int id;
        try {
            id = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            // Covers: "Invalid input types"
            throw new IllegalArgumentException(
                    "✗ Invalid input: '" + input.trim() + "' is not a number. " +
                    "Event ID must be a numeric value (e.g. 101).");
        }
        if (id < 1) {
            throw new IllegalArgumentException(
                    "✗ Event ID must be a positive integer. Got: " + id + ".");
        }
        return id;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  BUSINESS RULE VALIDATORS
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Checks that an Event ID does not already exist in the repository.
     *
     * Covers spec requirement: "Numeric and unique Event IDs"
     *
     * @param id      the candidate ID
     * @param events  current event list to check against
     * @throws IllegalArgumentException if the ID is already taken
     */
    public static void validateEventIdUnique(int id, ArrayList<Event> events) {
        for (Event e : events) {
            if (e.getEventId() == id) {
                throw new IllegalArgumentException(
                        "✗ Event ID " + id + " already exists. " +
                        "Each event must have a unique ID.");
            }
        }
    }

    /**
     * Checks that an event with the given ID actually exists.
     *
     * Covers spec requirement: "Non-existent events"
     *
     * @param id      the ID to look up
     * @param events  current event list
     * @return the matching Event
     * @throws IllegalArgumentException if no event has this ID
     */
    public static Event validateEventExists(int id, ArrayList<Event> events) {
        for (Event e : events) {
            if (e.getEventId() == id) return e;
        }
        // Covers: "Non-existent events"
        throw new IllegalArgumentException(
                "✗ No event found with ID " + id + ". " +
                "Please check the event list and try again.");
    }

    /**
     * Checks that a student is not already registered or waitlisted for
     * the given event.
     *
     * Covers spec requirement: "Duplicate registrations"
     *
     * @param event      the event to check
     * @param studentId  the student's ID
     * @throws IllegalArgumentException if already involved
     */
    public static void validateNotDuplicate(Event event, String studentId) {
        if (event.isAlreadyInvolved(studentId)) {
            // Determine whether they are registered or waitlisted for a precise message
            String status = event.getRegisteredParticipants().contains(studentId)
                    ? "registered" : "waitlisted";
            // Covers: "Duplicate registrations"
            throw new IllegalArgumentException(
                    "✗ Duplicate registration: you are already " + status +
                    " for '" + event.getEventName() + "'.");
        }
    }

    /**
     * Validates a student ID string — must be non-empty and start with a letter.
     *
     * @throws IllegalArgumentException if invalid
     */
    public static void validateStudentId(String studentId) {
        requireNonEmpty(studentId, "Student number");
        if (!Character.isLetter(studentId.trim().charAt(0))) {
            throw new IllegalArgumentException(
                    "✗ Student number must start with a letter (e.g. S101). " +
                    "Got: '" + studentId.trim() + "'.");
        }
    }
}