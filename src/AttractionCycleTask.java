import java.util.Objects;

/**
 * Runnable task executing a configured number of cycles on one Attraction
 * inside a thread pool and reporting served visitors back to ThemePark.
 */
public class AttractionCycleTask implements Runnable {

    private static final long CYCLE_PAUSE_MS = 35L;

    private final ThemePark park;
    private final Attraction attraction;
    private final int cyclesToRun;

    /** Constructs a concurrent cycle task for one attraction. */
    public AttractionCycleTask(ThemePark park, Attraction attraction, int cyclesToRun) {
        this.park = Objects.requireNonNull(park, "ThemePark reference cannot be null.");
        this.attraction = Objects.requireNonNull(attraction, "Attraction reference cannot be null.");
        if (cyclesToRun <= 0) {
            throw new IllegalArgumentException("Cycles to run must be positive, got: " + cyclesToRun);
        }
        this.cyclesToRun = cyclesToRun;
    }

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
