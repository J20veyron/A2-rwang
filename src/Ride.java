import java.util.Objects;

/**
 * Represents a mechanical theme park Ride (such as a roller coaster or merry-go-round).
 * Extends Attraction and implements Inspectable because rides require periodic technical
 * safety inspections and only run when at least one visitor is waiting and the ride is open.
 */
public class Ride extends Attraction implements Inspectable {

    /** Default minimum rider height requirement in centimetres. */
    private static final int DEFAULT_MIN_HEIGHT_CM = 120;

    private int minHeightCm;
    private boolean closedForInspection;
    private String lastInspectionReport;

    /**
     * Constructs a Ride with all parameters specified.
     *
     * @param id          unique positive numeric attraction ID
     * @param name        ride name
     * @param maxCapacity maximum visitors per ride cycle
     * @param operator    initial staff operator (may be null)
     * @param minHeightCm minimum height requirement in cm (>= 0)
     */
    public Ride(int id, String name, int maxCapacity, Staff operator, int minHeightCm) {
        super(id, name, maxCapacity, operator);
        if (minHeightCm < 0) {
            throw new IllegalArgumentException("Minimum height cannot be negative, got: " + minHeightCm);
        }
        this.minHeightCm = minHeightCm;
        this.closedForInspection = false;
        this.lastInspectionReport = "Not yet inspected";
    }

    /**
     * Overloaded constructor defaulting minHeightCm to 120 cm and operator to null.
     *
     * @param id          unique positive numeric attraction ID
     * @param name        ride name
     * @param maxCapacity maximum visitors per ride cycle
     */
    public Ride(int id, String name, int maxCapacity) {
        this(id, name, maxCapacity, null, DEFAULT_MIN_HEIGHT_CM);
    }

    /** Returns the minimum rider height requirement in centimetres. */
    public int getMinHeightCm() {
        return minHeightCm;
    }

    /**
     * Updates the minimum height requirement and logs the change.
     *
     * @param minHeightCm new height threshold in cm (>= 0)
     */
    public void setMinHeightCm(int minHeightCm) {
        if (minHeightCm < 0) {
            throw new IllegalArgumentException("Minimum height cannot be negative, got: " + minHeightCm);
        }
        int oldH = this.minHeightCm;
        this.minHeightCm = minHeightCm;
        System.out.println("[Ride] '" + getName() + "' min height updated: " + oldH + "cm -> " + this.minHeightCm + "cm.");
    }

    /** Returns the inspectable name of this ride. */
    @Override
    public String getInspectableName() {
        return "Ride '" + getName() + "' (ID " + getId() + ")";
    }

    /** Closes the ride while a safety inspection is underway. */
    @Override
    public void closeForInspection() {
        this.closedForInspection = true;
        this.lastInspectionReport = "Closed - safety inspection in progress";
        System.out.println("[Ride] '" + getName() + "' is now CLOSED for safety inspection.");
    }

    /**
     * Records the inspection outcome; reopens the ride only if the safety check passed.
     *
     * @param inspectorName name of inspecting staff member
     * @param passed        true if inspection passed
     * @param notes         concise inspection notes (comma/semicolon free)
     */
    @Override
    public void recordInspection(String inspectorName, boolean passed, String notes) {
        Objects.requireNonNull(inspectorName, "Inspector name cannot be null.");
        String cleanNotes = (notes == null || notes.trim().isEmpty()) ? "Routine check" : notes.trim().replace(",", " ").replace(";", " ");
        this.closedForInspection = !passed;
        this.lastInspectionReport = (passed ? "PASSED" : "FAILED") + " by " + inspectorName + " (" + cleanNotes + ")";
        System.out.println("[Ride] Recorded inspection on '" + getName() + "': " + lastInspectionReport
                + " | Closed? " + closedForInspection);
    }

    /** Returns true if this ride is currently closed for or due to inspection. */
    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    /** Returns the latest inspection report string. */
    @Override
    public String getInspectionStatus() {
        return lastInspectionReport;
    }

    /**
     * Checks minimum height requirements before allowing a visitor to join the ride queue.
     *
     * @param visitor visitor attempting to join the queue
     * @return true if added, false if null or below minHeightCm
     */
    @Override
    public boolean joinWaitingLine(Visitor visitor) {
        if (visitor == null) {
            return super.joinWaitingLine(null);
        }
        if (visitor.getHeightCm() < minHeightCm) {
            System.out.println("[WaitingLine REFUSED] " + visitor.getName()
                    + " (ID " + visitor.getId() + ", Height " + visitor.getHeightCm()
                    + "cm) does not meet minimum height " + minHeightCm
                    + "cm for Ride '" + getName() + "'.");
            return false;
        }
        return super.joinWaitingLine(visitor);
    }

    /**
     * A ride may only run if it is not closed for inspection and has at least one visitor waiting.
     *
     * @return null if ready to run, or a refusal reason otherwise
     */
    @Override
    protected String checkCycleSpecificRules() {
        if (closedForInspection) {
            return "ride is currently closed for safety inspection (" + lastInspectionReport + ").";
        }
        if (isWaitingLineEmpty()) {
            return "waiting line is empty (rides do not run with 0 visitors).";
        }
        return null;
    }

    /** Returns the attraction type label "Ride". */
    @Override
    public String getAttractionType() {
        return "Ride";
    }

    /**
     * Package-private restoration helper used by ParkIO to restore persisted inspection state.
     *
     * @param closed persisted closure status
     * @param report persisted inspection status report
     */
    void restoreInspectionState(boolean closed, String report) {
        this.closedForInspection = closed;
        this.lastInspectionReport = (report == null || report.isEmpty()) ? "Not yet inspected" : report;
    }

    /** Returns a formatted summary of this Ride including height and inspection status. */
    @Override
    public String toString() {
        return super.toString()
                + " | MinHeight: " + minHeightCm + "cm"
                + " | ClosedForInspection: " + (closedForInspection ? "Yes" : "No")
                + " | Inspection: " + lastInspectionReport;
    }
}
