import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

/**
 * Event.java
 * Models a single campus event for the Section 2.4 standalone project.
 *
 * Two distinct states maintained (spec requirement):
 *   State 1 — registeredParticipants : ArrayList<String>
 *             ArrayList chosen for ordered storage and O(1) contains/remove.
 *   State 2 — waitlist               : Queue<String> (LinkedList implementation)
 *             Queue enforces FIFO — first waitlisted student is first promoted.
 */
public class Event {

    // ── Spec-required fields ─────────────────────────────────────────────────
    private int     eventId;
    private String  eventName;
    private String  eventDate;       // dd/mm/yyyy
    private String  eventTime;       // HH:mm
    private String  location;
    private int     maxParticipants;
    private boolean cancelled;

    // ── Two distinct states ──────────────────────────────────────────────────
    private ArrayList<String> registeredParticipants;
    private Queue<String>     waitlist;

    // ── Constructor ──────────────────────────────────────────────────────────
    public Event(int eventId, String eventName, String eventDate,
                 String eventTime, String location, int maxParticipants) {
        this.eventId             = eventId;
        this.eventName           = eventName;
        this.eventDate           = eventDate;
        this.eventTime           = eventTime;
        this.location            = location;
        this.maxParticipants     = maxParticipants;
        this.cancelled           = false;
        this.registeredParticipants = new ArrayList<>();
        this.waitlist               = new LinkedList<>();
    }

    // ── State helpers ────────────────────────────────────────────────────────
    public boolean hasSpace()                     { return registeredParticipants.size() < maxParticipants; }
    public boolean isAlreadyInvolved(String id)   { return registeredParticipants.contains(id) || waitlist.contains(id); }
    public void    addRegistered(String id)        { registeredParticipants.add(id); }
    public void    addToWaitlist(String id)        { waitlist.add(id); }
    public boolean removeRegistered(String id)     { return registeredParticipants.remove(id); }
    public boolean removeFromWaitlist(String id)   { return waitlist.remove(id); }
    public String  promoteFromWaitlist()           { return waitlist.poll(); }

    // ── Display ──────────────────────────────────────────────────────────────

    /**
     * One-line summary row for event tables.
     * Shows registered count and waitlist count as required by spec.
     */
    public void printSummary() {
        String tag = cancelled ? " [CANCELLED]" : "";
        System.out.printf(
            "  │ %-5d │ %-26s │ %-10s │ %-5s │ %-16s │ %3d/%-3d │ WL:%-3d │%s%n",
            eventId, eventName, eventDate, eventTime, location,
            registeredParticipants.size(), maxParticipants,
            waitlist.size(), tag
        );
    }

    /**
     * Full detail block — shows all registered participants and all waitlist
     * entries in order. Required by spec when displaying search results:
     * "Full event details must be displayed, including registration and
     *  waitlist counts."
     */
    public void printFullDetails() {
        System.out.println("  ┌──────────────────────────────────────────────┐");
        System.out.printf ("  │  Event ID   : %-31d│%n", eventId);
        System.out.printf ("  │  Name       : %-31s│%n", eventName + (cancelled ? " [CANCELLED]" : ""));
        System.out.printf ("  │  Date       : %-31s│%n", eventDate);
        System.out.printf ("  │  Time       : %-31s│%n", eventTime);
        System.out.printf ("  │  Location   : %-31s│%n", location);
        System.out.printf ("  │  Capacity   : %d / %-28d│%n",
                registeredParticipants.size(), maxParticipants);
        System.out.println("  ├──────────────────────────────────────────────┤");
        System.out.printf ("  │  REGISTERED (%d):%-29s│%n",
                registeredParticipants.size(), "");
        if (registeredParticipants.isEmpty()) {
            System.out.println("  │    (none)                                    │");
        } else {
            for (String s : registeredParticipants) {
                System.out.printf("  │    • %-40s│%n", s);
            }
        }
        System.out.println("  ├──────────────────────────────────────────────┤");
        System.out.printf ("  │  WAITLIST   (%d):%-29s│%n",
                waitlist.size(), "");
        if (waitlist.isEmpty()) {
            System.out.println("  │    (none)                                    │");
        } else {
            int pos = 1;
            for (String s : waitlist) {
                System.out.printf("  │    %d. %-41s│%n", pos++, s);
            }
        }
        System.out.println("  └──────────────────────────────────────────────┘");
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int               getEventId()                { return eventId;             }
    public String            getEventName()              { return eventName;           }
    public String            getEventDate()              { return eventDate;           }
    public String            getEventTime()              { return eventTime;           }
    public String            getLocation()               { return location;            }
    public int               getMaxParticipants()        { return maxParticipants;     }
    public boolean           isCancelled()               { return cancelled;           }
    public ArrayList<String> getRegisteredParticipants() { return registeredParticipants; }
    public Queue<String>     getWaitlist()               { return waitlist;            }

    // ── Setters ───────────────────────────────────────────────────────────────
    public void setCancelled(boolean cancelled) { this.cancelled = cancelled; }
}