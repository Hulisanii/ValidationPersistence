import java.io.*;
import java.util.ArrayList;

/**
 * FileHandler.java
 * Handles all file input/output for Section 2.4 persistence requirements.
 *
 * Spec requires:
 *   ✓ Save events, registrations, and waitlists to files
 *   ✓ Load all saved data automatically when the program starts
 *
 * Three separate plain-text files — pipe-delimited for easy parsing:
 *
 *   data/events.dat
 *     eventId|eventName|eventDate|eventTime|location|maxParticipants|cancelled
 *     Example: 101|Tech Talk|15/08/2025|09:00|Main Hall|30|false
 *
 *   data/registrations.dat
 *     eventId|studentId
 *     Example: 101|S101
 *
 *   data/waitlists.dat
 *     eventId|studentId    (FIFO order preserved — first line = first to promote)
 *     Example: 101|S103
 *
 * Error handling: all I/O is wrapped in try/catch. If a file is missing,
 * corrupt, or unreadable, the system logs the problem and continues — it
 * never crashes on a file error. Missing files on first run are silently
 * ignored (empty list returned).
 */
public class FileHandler {

    // ── File paths ────────────────────────────────────────────────────────────
    private static final String EVENTS_FILE        = "data/events.dat";
    private static final String REGISTRATIONS_FILE = "data/registrations.dat";
    private static final String WAITLISTS_FILE     = "data/waitlists.dat";

    // ── Private constructor — static utility class ────────────────────────────
    private FileHandler() {}

    // ════════════════════════════════════════════════════════════════════════
    //  SAVE  (spec: "Save events, registrations, and waitlists to files")
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Saves all three data files in one call.
     * Called after every state-changing operation so no data is ever lost.
     *
     * @param events  the current in-memory event list
     */
    public static void saveAll(ArrayList<Event> events) {
        ensureDataDirExists();
        saveEvents(events);
        saveRegistrations(events);
        saveWaitlists(events);
    }

    // ── events.dat ────────────────────────────────────────────────────────────
    private static void saveEvents(ArrayList<Event> events) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(EVENTS_FILE))) {
            for (Event e : events) {
                pw.println(
                    e.getEventId()         + "|" +
                    e.getEventName()       + "|" +
                    e.getEventDate()       + "|" +
                    e.getEventTime()       + "|" +
                    e.getLocation()        + "|" +
                    e.getMaxParticipants() + "|" +
                    e.isCancelled()
                );
            }
        } catch (IOException ex) {
            System.out.println("  [FileHandler] ERROR saving events.dat: " + ex.getMessage());
        }
    }

    // ── registrations.dat ─────────────────────────────────────────────────────
    private static void saveRegistrations(ArrayList<Event> events) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(REGISTRATIONS_FILE))) {
            for (Event e : events) {
                for (String sid : e.getRegisteredParticipants()) {
                    pw.println(e.getEventId() + "|" + sid);
                }
            }
        } catch (IOException ex) {
            System.out.println("  [FileHandler] ERROR saving registrations.dat: " + ex.getMessage());
        }
    }

    // ── waitlists.dat ─────────────────────────────────────────────────────────
    private static void saveWaitlists(ArrayList<Event> events) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(WAITLISTS_FILE))) {
            for (Event e : events) {
                for (String sid : e.getWaitlist()) { // Queue iteration = FIFO order
                    pw.println(e.getEventId() + "|" + sid);
                }
            }
        } catch (IOException ex) {
            System.out.println("  [FileHandler] ERROR saving waitlists.dat: " + ex.getMessage());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  LOAD  (spec: "Load all saved data automatically when the program starts")
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Loads all three files at startup and returns a fully populated event list.
     *
     * Load order matters:
     *   1. events.dat       — create Event objects (empty lists)
     *   2. registrations.dat — populate registered participant lists
     *   3. waitlists.dat    — populate FIFO queues
     *
     * Missing files → silently returns empty list (first-run scenario).
     * Corrupt lines → skipped with a warning, rest of file continues loading.
     *
     * @return ArrayList<Event> with all saved state restored
     */
    public static ArrayList<Event> loadAll() {
        ArrayList<Event> events = loadEvents();
        if (!events.isEmpty()) {
            loadRegistrations(events);
            loadWaitlists(events);
        }
        return events;
    }

    // ── Load events.dat ───────────────────────────────────────────────────────
    private static ArrayList<Event> loadEvents() {
        ArrayList<Event> events = new ArrayList<>();
        File f = new File(EVENTS_FILE);
        if (!f.exists()) return events; // first run — no file yet

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            int lineNum = 0;
            while ((line = br.readLine()) != null) {
                lineNum++;
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] p = line.split("\\|", -1);
                if (p.length < 7) {
                    System.out.println("  [FileHandler] Skipping malformed line "
                            + lineNum + " in events.dat.");
                    continue;
                }

                try {
                    int     id        = Integer.parseInt(p[0]);
                    String  name      = p[1];
                    String  date      = p[2];
                    String  time      = p[3];
                    String  location  = p[4];
                    int     maxP      = Integer.parseInt(p[5]);
                    boolean cancelled = Boolean.parseBoolean(p[6]);

                    Event e = new Event(id, name, date, time, location, maxP);
                    e.setCancelled(cancelled);
                    events.add(e);

                } catch (NumberFormatException ex) {
                    System.out.println("  [FileHandler] Skipping corrupt line "
                            + lineNum + " in events.dat: " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            System.out.println("  [FileHandler] ERROR reading events.dat: "
                    + ex.getMessage());
        }
        return events;
    }

    // ── Load registrations.dat ────────────────────────────────────────────────
    private static void loadRegistrations(ArrayList<Event> events) {
        File f = new File(REGISTRATIONS_FILE);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] p = line.split("\\|", -1);
                if (p.length < 2) continue;

                try {
                    int    eventId = Integer.parseInt(p[0]);
                    String sid     = p[1];
                    Event  target  = findById(events, eventId);
                    if (target != null) {
                        target.addRegistered(sid);
                    }
                } catch (NumberFormatException ex) {
                    System.out.println("  [FileHandler] Skipping corrupt line "
                            + "in registrations.dat: " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            System.out.println("  [FileHandler] ERROR reading registrations.dat: "
                    + ex.getMessage());
        }
    }

    // ── Load waitlists.dat ────────────────────────────────────────────────────
    private static void loadWaitlists(ArrayList<Event> events) {
        File f = new File(WAITLISTS_FILE);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                String[] p = line.split("\\|", -1);
                if (p.length < 2) continue;

                try {
                    int    eventId = Integer.parseInt(p[0]);
                    String sid     = p[1];
                    Event  target  = findById(events, eventId);
                    if (target != null) {
                        target.addToWaitlist(sid);
                    }
                } catch (NumberFormatException ex) {
                    System.out.println("  [FileHandler] Skipping corrupt line "
                            + "in waitlists.dat: " + ex.getMessage());
                }
            }
        } catch (IOException ex) {
            System.out.println("  [FileHandler] ERROR reading waitlists.dat: "
                    + ex.getMessage());
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private static Event findById(ArrayList<Event> events, int id) {
        for (Event e : events) {
            if (e.getEventId() == id) return e;
        }
        return null;
    }

    private static void ensureDataDirExists() {
        File dir = new File("data");
        if (!dir.exists()) dir.mkdirs();
    }
}