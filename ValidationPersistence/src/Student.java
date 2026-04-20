/**
 * Student.java
 * Represents a student user. Extends User (inheritance).
 *
 * Student can:
 *   - Register for events (triggers duplicate check, non-existent event check)
 *   - Search events by name or date
 *   - View registration status
 *
 * displayMenu() overrides the abstract method in User (polymorphism).
 */
public class Student extends User {

    public Student(String userId, String name) {
        super(userId, name, "Student");
    }

    @Override
    public void displayMenu() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.printf ("║  STUDENT MENU  %-27s║%n", "(" + getUserId() + ")");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  1.  View Available Events               ║");
        System.out.println("║  2.  Register for an Event               ║");
        System.out.println("║  3.  Cancel Registration                 ║");
        System.out.println("║  4.  View My Status                      ║");
        System.out.println("║  5.  Search by Event Name                ║");
        System.out.println("║  6.  Search by Event Date                ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  0.  Switch Role / Exit                  ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.print  ("  Enter choice: ");
    }
}