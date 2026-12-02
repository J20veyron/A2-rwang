/**
 * Represents a live-performance Show in the theme park.
 * Extends Attraction, does not implement Inspectable, and may run an empty-house cycle.
 */
public class Show extends Attraction {

    private static final int DEFAULT_DURATION_MINUTES = 30;

    private String showTheme;
    private int durationMinutes;

    /** Constructs a Show with explicit theme, duration, and optional operator. */
    public Show(int id, String name, int maxCapacity, Staff operator, String showTheme, int durationMinutes) {
        super(id, name, maxCapacity, operator);
        this.showTheme = validateCsvText(showTheme, "Show theme");
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Show duration must be positive, got: " + durationMinutes);
        }
        this.durationMinutes = durationMinutes;
    }

    /** Overloaded constructor defaulting duration to 30 minutes and operator to null. */
    public Show(int id, String name, int maxCapacity, String showTheme) {
        this(id, name, maxCapacity, null, showTheme, DEFAULT_DURATION_MINUTES);
    }

    public String getShowTheme() { return showTheme; }

    /** Updates the show theme after validation and logs the change. */
    public void setShowTheme(String showTheme) {
        String oldTheme = this.showTheme;
        this.showTheme = validateCsvText(showTheme, "Show theme");
        System.out.println("[Show] '" + getName() + "' theme updated: '" + oldTheme + "' -> '" + this.showTheme + "'.");
    }

    public int getDurationMinutes() { return durationMinutes; }

    /** Updates performance duration and logs the change. */
    public void setDurationMinutes(int durationMinutes) {
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Show duration must be positive, got: " + durationMinutes);
        }
        int oldDur = this.durationMinutes;
        this.durationMinutes = durationMinutes;
        System.out.println("[Show] '" + getName() + "' duration updated: " + oldDur + " -> " + this.durationMinutes + " mins.");
    }

    /** Shows may run even when the waiting line is empty. */
    @Override
    protected String checkCycleSpecificRules() { return null; }

    @Override
    public String getAttractionType() { return "Show"; }

    @Override
    public String toString() {
        return super.toString() + " | Theme: " + showTheme + " | Duration: " + durationMinutes + " mins";
    }
}
