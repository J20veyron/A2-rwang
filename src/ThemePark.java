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
 * Manages the entire collection of attractions in the theme park.
 * Provides O(1) lookup by numeric attraction ID via HashMap, distinct visitor counting
 * across all attractions via HashSet, and thread-safe concurrent execution of attractions
 * using a fixed-size ExecutorService thread pool and synchronized shared tallying.
 */
public class ThemePark {

    private final String parkName;
    private final Map<Integer, Attraction> attractions;
    private int concurrentVisitorsServed;

    /**
     * Constructs a ThemePark with the specified park name.
     *
     * @param parkName display name of the theme park
     */
    public ThemePark(String parkName) {
        Objects.requireNonNull(parkName, "Park name cannot be null.");
        String trimmed = parkName.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Park name cannot be blank.");
        }
        if (trimmed.contains(",") || trimmed.contains(";")) {
            throw new IllegalArgumentException("Park name cannot contain ',' or ';': " + trimmed);
        }
        this.parkName = trimmed;
        this.attractions = new HashMap<Integer, Attraction>();
        this.concurrentVisitorsServed = 0;
    }

    /** Returns the theme park name. */
    public String getParkName() {
        return parkName;
    }

    /** Returns the number of registered attractions in the park. */
    public int getAttractionCount() {
        return attractions.size();
    }

    /**
     * Registers an attraction keyed by its unique numeric ID in the park's HashMap.
     *
     * @param attraction attraction to register
     * @return true if registered successfully, false if null or duplicate ID
     */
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

    /**
     * Retrieves an attraction directly in a single step by its numeric ID using HashMap.get().
     *
     * @param attractionId numeric ID of the attraction
     * @return matching Attraction, or null if not registered
     */
    public Attraction getAttractionById(int attractionId) {
        Attraction found = attractions.get(attractionId);
        if (found == null) {
            System.out.println("[ThemePark] Lookup ID " + attractionId + " in '" + parkName + "' -> NOT FOUND.");
        } else {
            System.out.println("[ThemePark] Lookup ID " + attractionId + " in '" + parkName + "' -> FOUND: " + found.getName()
                    + " (" + found.getAttractionType() + ").");
        }
        return found;
    }

    /**
     * Returns a snapshot list of all registered attractions.
     *
     * @return list of registered attractions
     */
    public List<Attraction> getAllAttractions() {
        return new ArrayList<Attraction>(attractions.values());
    }

    /**
     * Reports seats served and cycles run for every registered attraction by iterating
     * the HashMap key set and looking up each value.
     *
     * @return total seats served across all attractions
     */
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

    /**
     * Collects all distinct visitors who have been served across all attractions today using a HashSet.
     * Relies on Visitor.equals() and Visitor.hashCode() so repeat visitors are counted only once.
     *
     * @return HashSet of distinct Visitor objects
     */
    public Set<Visitor> getDistinctVisitorsServed() {
        Set<Visitor> uniqueVisitors = new HashSet<Visitor>();
        Iterator<Integer> keyIter = attractions.keySet().iterator();
        while (keyIter.hasNext()) {
            Attraction attr = attractions.get(keyIter.next());
            List<Visitor> history = attr.getVisitHistorySnapshot();
            Iterator<Visitor> histIter = history.iterator();
            while (histIter.hasNext()) {
                uniqueVisitors.add(histIter.next());
            }
        }
        return uniqueVisitors;
    }

    /**
     * Reports the total number of distinct visitors admitted across the whole park today.
     *
     * @return count of distinct visitors
     */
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

    // =========================================================================
    // Part 8: Concurrent Execution & Synchronized Shared Tally
    // =========================================================================

    /**
     * Resets the shared park-wide concurrent visitor counter before a concurrent run.
     */
    public synchronized void resetConcurrentVisitorsServed() {
        this.concurrentVisitorsServed = 0;
        System.out.println("[ThemePark-Concurrency] Shared park-wide visitor tally reset to 0.");
    }

    /**
     * Safely adds visitors served during a concurrent attraction cycle to the park-wide tally.
     * Synchronized to prevent lost updates when multiple threads call this method simultaneously.
     *
     * @param count number of visitors served in the completed cycle (> 0)
     */
    public synchronized void addConcurrentVisitorsServed(int count) {
        if (count <= 0) {
            return;
        }
        // Explicit read-modify-write inside a synchronized critical section
        int current = this.concurrentVisitorsServed;
        this.concurrentVisitorsServed = current + count;
        System.out.println("[ThemePark-Concurrency] [" + Thread.currentThread().getName()
                + "] Updated park-wide tally by +" + count + " -> Total: " + this.concurrentVisitorsServed);
    }

    /**
     * Returns the thread-safe park-wide total of visitors served during concurrent execution.
     *
     * @return concurrent visitors served total
     */
    public synchronized int getConcurrentVisitorsServed() {
        return concurrentVisitorsServed;
    }

    /**
     * Runs the specified attractions concurrently using a fixed-size thread pool, waits for all
     * tasks to finish via shutdown() + awaitTermination(), and returns the final park-wide tally.
     *
     * @param targets           list of attractions to operate concurrently
     * @param cyclesPerAttraction number of cycles each attraction task will attempt
     * @param poolSize          maximum number of worker threads in the fixed thread pool
     * @return final synchronised count of visitors served concurrently (may be a partial tally if
     *         execution timed out or was interrupted before all tasks completed)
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

        // Stop accepting new tasks, then wait until every submitted task completes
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
