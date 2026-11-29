import java.util.Objects;

/**
 * Runnable task that runs a configured number of cycles on a single Attraction
 * inside a worker thread, reporting each completed cycle back to the parent ThemePark.
 * Implements Runnable rather than extending Thread so the single-inheritance slot stays free.
 */
public class AttractionCycleTask implements Runnable {

    /** Short pause (ms) between cycles to make concurrent thread interleaving observable. */
    private static final long CYCLE_PAUSE_MS = 35L;

    private final ThemePark park;
    private final Attraction attraction;
    private final int cyclesToRun;

    /**
     * Constructs a concurrent cycle task for one attraction.
     *
     * @param park        owning ThemePark tracking the shared visitor tally
     * @param attraction  target attraction to operate
     * @param cyclesToRun number of cycles to attempt (> 0)
     */
    public AttractionCycleTask(ThemePark park, Attraction attraction, int cyclesToRun) {
        this.park = Objects.requireNonNull(park, "ThemePark reference cannot be null.");
        this.attraction = Objects.requireNonNull(attraction, "Attraction reference cannot be null.");
        if (cyclesToRun <= 0) {
            throw new IllegalArgumentException("Cycles to run must be positive, got: " + cyclesToRun);
        }
        this.cyclesToRun = cyclesToRun;
    }

    /**
     * Executes the attraction's cycles sequentially within this worker thread while running
     * in parallel with other AttractionCycleTask instances on the thread pool.
     */
    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        System.out.println("[Task START] Thread '" + threadName + "' operating "
                + attraction.getAttractionType() + " '" + attraction.getName() + "'.");

        for (int c = 1; c <= cyclesToRun; c++) {
            int served = attraction.runCycle();
            if (served > 0) {
                park.addConcurrentVisitorsServed(served);
            }
            try {
                Thread.sleep(CYCLE_PAUSE_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[Task INTERRUPTED] Thread '" + threadName + "' on '"
                        + attraction.getName() + "' interrupted: " + e.getMessage());
                break;
            }
        }

        System.out.println("[Task END] Thread '" + threadName + "' finished all scheduled cycles for '"
                + attraction.getName() + "'.");
    }
}
