import java.util.ArrayList;
import java.util.Scanner;

/**
 * Main.java
 * Entry point for the Section 2.4 — Search, Validation, Error Handling,
 * and Persistence standalone project.
 *
 * Startup sequence:
 *   1. Print banner
 *   2. Load all saved data from file (events, registrations, waitlists)
 *   3. Seed 3 sample events if no data exists yet
 *   4. Role selection loop — user picks Staff or Student each session
 *   5. Route to the correct menu loop
 *
 * Two roles to exercise all 2.4 requirements:
 *   STAFF  — creates events (every validation rule triggered),
 *             searches by name/date
 *   STUDENT — registers (duplicate + non-existent event errors),
 *             cancels, views status, searches by name/date
 *
 * All exceptions from ValidationHandler are caught here or in the
 * repository — the program never crashes from user input.
 */
public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        printBanner();

        // ── Load persistence (spec: "Load all saved data automatically") ───────
        System.out.println("  Loading saved data...");
        ArrayList<Event> events = FileHandler.loadAll();
        System.out.println("  " + events.size() + " event(s) loaded from file.");

        // ── Seed sample events on first run ──────────────────────────────────
        if (events.isEmpty()) {
            seedSampleEvents(events);
            FileHandler.saveAll(events);
            System.out.println("  3 sample events created for demonstration.");
        }
        System.out.println();

        // ── Build shared managers ─────────────────────────────────────────────
        EventRepository repo          = new EventRepository(events, scanner);
        SearchManager   searchManager = new SearchManager(events, scanner);

        // ── Role selection loop ───────────────────────────────────────────────
        boolean systemRunning = true;
        while (systemRunning) {
            System.out.println("╔══════════════════════════════════════════╗");
            System.out.println("║  SELECT YOUR ROLE                        ║");
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║  1.  Staff                               ║");
            System.out.println("║  2.  Student                             ║");
            System.out.println("║  0.  Exit System                         ║");
            System.out.println("╚══════════════════════════════════════════╝");
            System.out.print  ("  Enter choice: ");
            String roleChoice = scanner.nextLine().trim();

            switch (roleChoice) {
                case "1":
                    Staff staff = promptStaffLogin(scanner);
                    System.out.println("\n  Welcome, " + staff + "\n");
                    runStaffMenu(staff, repo, searchManager, scanner);
                    break;

                case "2":
                    Student student = promptStudentLogin(scanner);
                    System.out.println("\n  Welcome, " + student + "\n");
                    runStudentMenu(student, repo, searchManager, scanner);
                    break;

                case "0":
                    systemRunning = false;
                    System.out.println("\n  All data saved. Goodbye.");
                    break;

                default:
                    System.out.println("  ✗ Invalid choice. Enter 1, 2, or 0.\n");
            }
        }

        scanner.close();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  STAFF MENU LOOP
    // ════════════════════════════════════════════════════════════════════════

    private static void runStaffMenu(Staff staff,
                                     EventRepository repo,
                                     SearchManager search,
                                     Scanner scanner) {
        boolean running = true;
        while (running) {
            System.out.println();
            staff.displayMenu();           // polymorphic call
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": repo.createEvent();        break;
                case "2": repo.viewAllEvents();      break;
                case "3": search.searchByName();     break;
                case "4": search.searchByDate();     break;
                case "0":
                    running = false;
                    System.out.println("  Logged out.\n");
                    break;
                default:
                    System.out.println("  ✗ Invalid option. Please try again.");
            }
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  STUDENT MENU LOOP
    // ════════════════════════════════════════════════════════════════════════

    private static void runStudentMenu(Student student,
                                       EventRepository repo,
                                       SearchManager search,
                                       Scanner scanner) {
        boolean running = true;
        while (running) {
            System.out.println();
            student.displayMenu();         // polymorphic call
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": repo.viewAllEvents();                              break;
                case "2": repo.registerForEvent(student.getUserId());        break;
                case "3": repo.cancelRegistration(student.getUserId());      break;
                case "4": repo.viewMyStatus(student.getUserId());            break;
                case "5": search.searchByName();                             break;
                case "6": search.searchByDate();                             break;
                case "0":
                    running = false;
                    System.out.println("  Logged out.\n");
                    break;
                default:
                    System.out.println("  ✗ Invalid option. Please try again.");
            }
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  LOGIN PROMPTS
    // ════════════════════════════════════════════════════════════════════════

    /** Prompts for staff name, returns a Staff object. Re-prompts if blank. */
    private static Staff promptStaffLogin(Scanner scanner) {
        String name;
        while (true) {
            System.out.print("  Enter your name: ");
            name = scanner.nextLine().trim();
            try {
                ValidationHandler.requireNonEmpty(name, "Name");
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("  " + e.getMessage());
            }
        }
        return new Staff("STAFF01", name);
    }

    /** Prompts for student number and name. Validates both. Re-prompts on error. */
    private static Student promptStudentLogin(Scanner scanner) {
        String studentId;
        while (true) {
            System.out.print("  Enter your Student Number (e.g. S101): ");
            studentId = scanner.nextLine().trim();
            try {
                ValidationHandler.validateStudentId(studentId);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("  " + e.getMessage());
            }
        }

        String name;
        while (true) {
            System.out.print("  Enter your Name: ");
            name = scanner.nextLine().trim();
            try {
                ValidationHandler.requireNonEmpty(name, "Name");
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("  " + e.getMessage());
            }
        }

        return new Student(studentId, name);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  SAMPLE EVENT SEEDING
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Seeds 3 sample events with mixed capacities:
     *   - Tech Talk (cap 2)  — fills quickly, great for waitlist demos
     *   - Career Fair (cap 1) — single slot, shows immediate full state
     *   - Art Exhibition (cap 50) — always available
     * Two events share the same date (15/08/2025) so date-search returns
     * multiple results, demonstrating that properly.
     */
    private static void seedSampleEvents(ArrayList<Event> events) {
        events.add(new Event(101, "Tech Talk",      "15/08/2025", "09:00", "Main Hall",   2));
        events.add(new Event(102, "Career Fair",    "15/08/2025", "13:00", "Auditorium",  1));
        events.add(new Event(103, "Art Exhibition", "03/10/2025", "14:00", "Gallery B",  50));
    }

    // ════════════════════════════════════════════════════════════════════════
    //  BANNER
    // ════════════════════════════════════════════════════════════════════════

    private static void printBanner() {
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║   CAMPUS EVENT MANAGEMENT SYSTEM                     ║");
        System.out.println("║   Section 2.4 — Search, Validation,                  ║");
        System.out.println("║                 Error Handling & Persistence         ║");
        System.out.println("║   Richfield Graduate Institute of Technology          ║");
        System.out.println("║   PROGRAMMING 731                                    ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.println();
    }
}