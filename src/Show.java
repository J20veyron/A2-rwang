import java.util.Objects;

/**
 * Represents a live-performance Show in the theme park.
 * Extends Attraction, does NOT implement Inspectable (stages do not require mechanical ride
 * inspections), and can run a scheduled cycle even when the waiting line is empty.
 */
public class Show extends Attraction {

    /** Default show duration in minutes. */
    private static final int DEFAULT_DURATION_MINUTES = 30;

    private String showTheme;
    private int durationMinutes;

    /**
     * Constructs a Show with explicit theme, duration, and optional operator.
     *
     * @param id              unique positive numeric attraction ID
     * @param name            show title
     * @param maxCapacity     maximum audience seats per performance
     * @param operator        initial staff operator (may be null)
     * @param showTheme       theme or genre of the performance
     * @param durationMinutes runtime in minutes (> 0)
     */
    public Show(int id, String name, int maxCapacity, Staff operator, String showTheme, int durationMinutes) {
        super(id, name, maxCapacity, operator);
        this.showTheme = validateTheme(showTheme);
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Show duration must be positive, got: " + durationMinutes);
        }
        this.durationMinutes = durationMinutes;
    }

    /**
     * Overloaded constructor defaulting duration to 30 minutes and operator to null.
     *
     * @param id          unique positive numeric attraction ID
     * @param name        show title
     * @param maxCapacity maximum audience seats per performance
     * @param showTheme   theme or genre of the performance
     */
    public Show(int id, String name, int maxCapacity, String showTheme) {
        this(id, name, maxCapacity, null, showTheme, DEFAULT_DURATION_MINUTES);
    }

    /**
     * Validates that the show theme is non-null, non-blank, and CSV-delimiter safe.
     *
     * @param rawTheme candidate theme string
     * @return trimmed valid theme
     */
    private static String validateTheme(String rawTheme) {
        Objects.requireNonNull(rawTheme, "Show theme cannot be null.");
        String trimmed = rawTheme.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Show theme cannot be blank.");
        }
        if (trimmed.contains(",") || trimmed.contains(";")) {
            throw new IllegalArgumentException("Show theme cannot contain ',' or ';': " + trimmed);
        }
        return trimmed;
    }

    /** Returns the theme of this show. */
    public String getShowTheme() {
        return showTheme;
    }

    /**
     * Updates the show theme after validation and logs the change.
     *
     * @param showTheme new valid theme
     */
    public void setShowTheme(String showTheme) {
        String oldTheme = this.showTheme;
        this.showTheme = validateTheme(showTheme);
        System.out.println("[Show] '" + getName() + "' theme updated: '" + oldTheme + "' -> '" + this.showTheme + "'.");
    }

    /** Returns the duration of each performance in minutes. */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * Updates the performance duration and logs the change.
     *
     * @param durationMinutes new duration in minutes (> 0)
     */
    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Show duration must be positive, got: " + durationMinutes);
        }
        int oldDur = this.durationMinutes;
        this.durationMinutes = durationMinutes;
        System.out.println("[Show] '" + getName() + "' duration updated: " + oldDur + " -> " + this.durationMinutes + " mins.");
    }

    /**
     * Shows run regardless of whether visitors are waiting (an empty-house performance is allowed).
     *
     * @return always null (no show-specific block when an operator is present)
     */
    @Override
    protected String checkCycleSpecificRules() {
        return null;
    }

    /** Returns the attraction type label "Show". */
    @Override
    public String getAttractionType() {
        return "Show";
    }

    /** Returns a formatted summary of this Show. */
    @Override
    public String toString() {
        return super.toString()
                + " | Theme: " + showTheme
                + " | Duration: " + durationMinutes + " mins";
    }
}
