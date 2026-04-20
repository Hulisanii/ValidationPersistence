/**
 * Staff.java
 * Represents a staff user. Extends User (inheritance).
 *
 * Staff can:
 *   - Create events (triggers validation of all 6 fields)
 *   - Search events by name or date
 *   - View all events (shows registration + waitlist counts)
 *
 * displayMenu() overrides the abstract method in User (polymorphism).
 */
public class Staff extends User {

    public Staff(String userId, String name) {
        super(userId, name, "Staff");
    }

    @Override
    public void displayMenu() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.printf ("║  STAFF MENU  %-29s║%n", "(" + getName() + ")");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  1.  Create Event  (tests validation)    ║");
        System.out.println("║  2.  View All Events                     ║");
        System.out.println("║  3.  Search by Event Name                ║");
        System.out.println("║  4.  Search by Event Date                ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  0.  Switch Role / Exit                  ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.print  ("  Enter choice: ");
    }
}