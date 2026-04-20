/**
 * User.java
 * Abstract base class for all system users.
 *
 * Demonstrates OOP inheritance and polymorphism required by the
 * technical requirements (Section 3):
 *   - Staff and Student both extend this class
 *   - displayMenu() is abstract: each subclass provides its own
 *     implementation (runtime polymorphism)
 *   - Common fields (userId, name, role) are defined once here
 *     and inherited by both subclasses
 */
public abstract class User {

    // ── Fields ───────────────────────────────────────────────────────────────
    private String userId;
    private String name;
    private String role; // "Staff" or "Student"

    // ── Constructor ──────────────────────────────────────────────────────────
    public User(String userId, String name, String role) {
        this.userId = userId;
        this.name   = name;
        this.role   = role;
    }

    // ── Abstract method — each subclass provides its own menu ────────────────
    public abstract void displayMenu();

    // ── Getters ──────────────────────────────────────────────────────────────
    public String getUserId() { return userId; }
    public String getName()   { return name;   }
    public String getRole()   { return role;   }

    @Override
    public String toString() {
        return name + " [" + role + " | ID: " + userId + "]";
    }
}