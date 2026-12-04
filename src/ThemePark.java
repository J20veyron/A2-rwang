import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Manages all attractions in the theme park using HashMap (by numeric ID),
 * HashSet (for distinct visitors across attractions), and a fixed thread pool
 * with synchronized shared tallying for concurrent operations.
 */
public class ThemePark {

    private final String parkName;
    private final Map<Integer, Attraction> attractions;
    private int concurrentVisitorsServed;

    /** Constructs a ThemePark after validating the park name. */
    public ThemePark(String parkName) {
        this.parkName = Attraction.validateCsvText(parkName, "Park name");
        this.attractions = new HashMap<Integer, Attraction>();
        this.concurrentVisitorsServed = 0;
    }

    public String getParkName() { return parkName; }

    public int getAttractionCount() { return attractions.size(); }

    /** Checks silently whether an attraction ID is already registered. */
    public boolean hasAttraction(int attractionId) { return attractions.containsKey(attractionId); }

    /** Registers an attraction keyed by unique ID in the park's HashMap. */
    public boolean registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("[ThemePark] Cannot register a null attraction.");
            return false;
        }
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("[ThemePark] Registration rejected: ID " + attraction.getId()
                    + " is already registered to '" + attractions.get(attraction.getId()).getName() + "'.");
            return false;
        }
        attractions.put(attraction.getId(), attraction);
        System.out.println("[ThemePark] Registered " + attraction.getAttractionType()
                + " '" + attraction.getName() + "' (ID " + attraction.getId()
                + ") in '" + parkName + "'. Total attractions: " + attractions.size() + ".");
        return true;
    }

    /** Retrieves an attraction directly in a single step by numeric ID via HashMap.get(). */
    public Attraction getAttractionById(int attractionId) {
        Attraction found = attractions.get(attractionId);
        if (found == null) {
            System.out.println("[ThemePark] Lookup ID " + attractionId + " in '" + parkName + "' -> NOT FOUND.");
        } else {
            System.out.println("[ThemePark] Lookup ID " + attractionId + " in '" + parkName + "' -> FOUND: "
                    + found.getName() + " (" + found.getAttractionType() + ").");
        }
        return found;
    }

    /** Returns a snapshot list of all registered attractions. */
    public List<Attraction> getAllAttractions() { return new ArrayList<Attraction>(attractions.values()); }

    /** Reports seats served and cycles run for every attraction via keySet().iterator(). */
    public int reportSeatsServedPerAttraction() {
        System.out.println("[ThemePark] === Seats Served Report for '" + parkName + "' ===");
        if (attractions.isEmpty()) {
            System.out.println("  (No attractions registered)");
            return 0;
        }
        int totalSeats = 0;
        Iterator<Integer> keyIter = attractions.keySet().iterator();
        while (keyIter.hasNext()) {
            Integer id = keyIter.next();
            Attraction attr = attractions.get(id);
            int seats = attr.getVisitHistoryCount();
            totalSeats += seats;
            System.out.println("  - ID " + id + " | " + attr.getAttractionType() + " '" + attr.getName()
                    + "': " + seats + " seat(s) served across " + attr.getCyclesRun() + " cycle(s).");
        }
        System.out.println("  Total seats served across all attractions: " + totalSeats + ".");
        return totalSeats;
    }

    /** Collects all distinct visitors served across all attractions via HashSet. */
    public Set<Visitor> getDistinctVisitorsServed() {
        Set<Visitor> uniqueVisitors = new HashSet<Visitor>();
        Iterator<Integer> keyIter = attractions.keySet().iterator();
        while (keyIter.hasNext()) {
            Attraction attr = attractions.get(keyIter.next());
            Iterator<Visitor> histIter = attr.getVisitHistorySnapshot().iterator();
            while (histIter.hasNext()) {
                uniqueVisitors.add(histIter.next());
            }
        }
        return uniqueVisitors;
    }

    /** Reports and returns the total number of distinct visitors admitted across the park. */
    public int reportDistinctVisitorCount() {
        Set<Visitor> distinct = getDistinctVisitorsServed();
        System.out.println("[ThemePark] Distinct visitors served across '" + parkName + "': " + distinct.size() + ".");
        Iterator<Visitor> iter = distinct.iterator();
        while (iter.hasNext()) {
            Visitor v = iter.next();
            System.out.println("  * " + v.getName() + " (ID " + v.getId() + ", Age " + v.getAge() + ")");
        }
        return distinct.size();
    }

    // --- Part 8: Concurrent Execution & Synchronized Shared Tally ---

    /** Resets the shared concurrent visitor counter before a concurrent run. */
    public synchronized void resetConcurrentVisitorsServed() {
        this.concurrentVisitorsServed = 0;
        System.out.println("[ThemePark-Concurrency] Shared park-wide visitor tally reset to 0.");
    }

    /** Thread-safe update of visitors served across concurrent attraction cycles. */
    public synchronized void addConcurrentVisitorsServed(int count) {
        if (count <= 0) {
            return;
        }
        this.concurrentVisitorsServed = this.concurrentVisitorsServed + count;
        System.out.println("[ThemePark-Concurrency] [" + Thread.currentThread().getName()
                + "] Updated park-wide tally by +" + count + " -> Total: " + this.concurrentVisitorsServed);
    }

    public synchronized int getConcurrentVisitorsServed() { return concurrentVisitorsServed; }

    /**
     * Runs attractions concurrently on a fixed thread pool and waits via shutdown() + awaitTermination().
     * Returns the final synchronised count (partial tally if timed out or interrupted).
     */
    public int runAttractionsConcurrently(List<Attraction> targets, int cyclesPerAttraction, int poolSize) {
        Objects.requireNonNull(targets, "Target attraction list cannot be null.");
        if (targets.isEmpty() || cyclesPerAttraction <= 0 || poolSize <= 0) {
            System.out.println("[ThemePark-Concurrency] Nothing to run concurrently (check targets, cycles, and poolSize).");
            return 0;
        }

        resetConcurrentVisitorsServed();
        System.out.println("[ThemePark-Concurrency] Starting fixed thread pool (size=" + poolSize
                + ") for " + targets.size() + " attractions, " + cyclesPerAttraction + " cycles each...");

        ExecutorService pool = Executors.newFixedThreadPool(poolSize);
        for (int i = 0; i < targets.size(); i++) {
            Attraction attraction = targets.get(i);
            if (attraction != null) {
                pool.execute(new AttractionCycleTask(this, attraction, cyclesPerAttraction));
            }
        }

        pool.shutdown();
        boolean allCompleted = false;
        try {
            allCompleted = pool.awaitTermination(30, TimeUnit.SECONDS);
            if (!allCompleted) {
                System.out.println("[ThemePark-Concurrency] WARNING: Timeout waiting for tasks; forcing shutdownNow().");
                pool.shutdownNow();
                if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                    System.out.println("[ThemePark-Concurrency] WARNING: Some worker tasks did not terminate within 5s.");
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[ThemePark-Concurrency] Interrupted while waiting for thread pool: " + e.getMessage());
            pool.shutdownNow();
        }

        int finalTotal = getConcurrentVisitorsServed();
        if (allCompleted) {
            System.out.println("[ThemePark-Concurrency] All attractions finished! Final park-wide visitors served: " + finalTotal + ".");
        } else {
            System.out.println("[ThemePark-Concurrency] WARNING: Not all attractions finished cleanly. Partial park-wide visitors served so far: " + finalTotal + ".");
        }
        return finalTotal;
    }
}
