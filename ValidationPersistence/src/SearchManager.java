import java.util.ArrayList;
import java.util.Scanner;

/**
 * SearchManager.java
 * Implements both search operations required by Section 2.4:
 *
 *   SEARCH BY NAME — partial or full match, case-insensitive.
 *     "Full event details must be displayed, including registration
 *      and waitlist counts." (spec)
 *
 *   SEARCH BY DATE — exact dd/mm/yyyy match.
 *     Same full-detail display requirement applies.
 *
 * Design decisions:
 *   - Name search is case-insensitive and matches substrings, so a
 *     query of "talk" finds "Tech Talk" and "Workshop Talk".
 *   - Date search uses exact match on the stored dd/mm/yyyy string.
 *     Date input is validated before searching.
 *   - Both searches display Event.printFullDetails() for each result,
 *     which shows participant list and waitlist — meeting the spec
 *     requirement for "full event details including registration and
 *     waitlist counts".
 *   - Zero-result searches print a clear "no results" message rather
 *     than leaving the screen blank.
 */
public class SearchManager {

    // ── Shared state ─────────────────────────────────────────────────────────
    private ArrayList<Event> events;
    private Scanner          scanner;

    // ── Constructor ──────────────────────────────────────────────────────────
    public SearchManager(ArrayList<Event> events, Scanner scanner) {
        this.events  = events;
        this.scanner = scanner;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  SEARCH BY EVENT NAME
    //  Spec: "Event Name (partial or full match)"
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Prompts for a name query and searches all events for a case-insensitive
     * partial or full match in the event name.
     *
     * Displays full details (including registered and waitlist counts) for
     * every matching event.
     */
    public void searchByName() {
        System.out.println("\n┌─ Search by Event Name ──────────────────────┐");
        System.out.print  ("│  Enter name (partial or full): ");
        String query = scanner.nextLine().trim();

        // Validate: non-empty search term
        try {
            ValidationHandler.requireNonEmpty(query, "Search query");
        } catch (IllegalArgumentException e) {
            System.out.println("│  " + e.getMessage());
            System.out.println("└────────────────────────────────────────────┘");
            return;
        }

        System.out.println("│  Searching for: '" + query + "'");
        System.out.println("└────────────────────────────────────────────┘");

        // Case-insensitive substring match
        String lowerQuery = query.toLowerCase();
        ArrayList<Event> results = new ArrayList<>();
        for (Event e : events) {
            if (e.getEventName().toLowerCase().contains(lowerQuery)) {
                results.add(e);
            }
        }

        printSearchResults(results, "name", "'" + query + "'");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  SEARCH BY EVENT DATE
    //  Spec: "Event Date"
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Prompts for a date in dd/mm/yyyy format, validates it, then searches
     * all events for an exact date match.
     *
     * Displays full details (including registered and waitlist counts) for
     * every event on that date.
     */
    public void searchByDate() {
        System.out.println("\n┌─ Search by Event Date ──────────────────────┐");
        System.out.print  ("│  Enter date (dd/mm/yyyy): ");
        String query = scanner.nextLine().trim();

        // Validate: date format (covers "Correct date and time formats"
        // and "Invalid input types" from spec)
        try {
            ValidationHandler.validateDate(query);
        } catch (IllegalArgumentException e) {
            System.out.println("│  " + e.getMessage());
            System.out.println("└────────────────────────────────────────────┘");
            return;
        }

        System.out.println("│  Searching for date: " + query);
        System.out.println("└────────────────────────────────────────────┘");

        // Exact date match
        ArrayList<Event> results = new ArrayList<>();
        for (Event e : events) {
            if (e.getEventDate().equals(query)) {
                results.add(e);
            }
        }

        printSearchResults(results, "date", query);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PRIVATE HELPERS
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Prints search results with full details for each matching event.
     *
     * "Full event details must be displayed, including registration and
     *  waitlist counts." — spec 2.4
     *
     * @param results    the matching events
     * @param searchType "name" or "date" (for the summary line)
     * @param query      the search term (for the summary line)
     */
    private void printSearchResults(ArrayList<Event> results,
                                    String searchType, String query) {
        if (results.isEmpty()) {
            System.out.println("  No events found matching " + searchType
                    + " " + query + ".");
            return;
        }

        System.out.println("  Found " + results.size()
                + " event(s) matching " + searchType + " " + query + ":\n");

        for (Event e : results) {
            // printFullDetails() shows: ID, name, date, time, location,
            // capacity (registered count / max), full registered list,
            // and full waitlist with positions — all required by spec.
            e.printFullDetails();
            System.out.println();
        }
    }
}