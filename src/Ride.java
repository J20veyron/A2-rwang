import java.util.Objects;

/**
 * Represents a mechanical theme park Ride. Extends Attraction and implements
 * Inspectable, enforcing minimum height requirements and safety inspection closures.
 */
public class Ride extends Attraction implements Inspectable {

    private static final int DEFAULT_MIN_HEIGHT_CM = 120;

    private int minHeightCm;
    private boolean closedForInspection;
    private String lastInspectionReport;

    /** Constructs a Ride with all parameters specified. */
    public Ride(int id, String name, int maxCapacity, Staff operator, int minHeightCm) {
        super(id, name, maxCapacity, operator);
        if (minHeightCm < 0) {
            throw new IllegalArgumentException("Minimum height cannot be negative, got: " + minHeightCm);
        }
        this.minHeightCm = minHeightCm;
        this.closedForInspection = false;
        this.lastInspectionReport = "Not yet inspected";
    }

    /** Overloaded constructor defaulting minHeightCm to 120 cm and operator to null. */
    public Ride(int id, String name, int maxCapacity) {
        this(id, name, maxCapacity, null, DEFAULT_MIN_HEIGHT_CM);
    }

    public int getMinHeightCm() { return minHeightCm; }

    /** Updates the minimum height requirement and logs the change. */
    public void setMinHeightCm(int minHeightCm) {
        if (minHeightCm < 0) {
            throw new IllegalArgumentException("Minimum height cannot be negative, got: " + minHeightCm);
        }
        int oldH = this.minHeightCm;
        this.minHeightCm = minHeightCm;
        System.out.println("[Ride] '" + getName() + "' min height updated: " + oldH + "cm -> " + this.minHeightCm + "cm.");
    }

    @Override
    public String getInspectableName() { return "Ride '" + getName() + "' (ID " + getId() + ")"; }

    @Override
    public void closeForInspection() {
        this.closedForInspection = true;
        this.lastInspectionReport = "Closed - safety inspection in progress";
        System.out.println("[Ride] '" + getName() + "' is now CLOSED for safety inspection.");
    }

    /** Records the inspection outcome; reopens the ride only if safety checks passed. */
    @Override
    public void recordInspection(String inspectorName, boolean passed, String notes) {
        Objects.requireNonNull(inspectorName, "Inspector name cannot be null.");
        String cleanNotes = (notes == null || notes.trim().isEmpty())
                ? "Routine check" : notes.trim().replace(",", " ").replace(";", " ");
        this.closedForInspection = !passed;
        this.lastInspectionReport = (passed ? "PASSED" : "FAILED") + " by " + inspectorName + " (" + cleanNotes + ")";
        System.out.println("[Ride] Recorded inspection on '" + getName() + "': " + lastInspectionReport
                + " | Closed? " + closedForInspection);
    }

    @Override
    public boolean isClosedForInspection() { return closedForInspection; }

    @Override
    public String getInspectionStatus() { return lastInspectionReport; }

    /** Checks minimum height requirements before adding a visitor to the ride queue. */
    @Override
    public synchronized boolean joinWaitingLine(Visitor visitor) {
        if (visitor == null) {
            return super.joinWaitingLine(null);
        }
        if (visitor.getHeightCm() < minHeightCm) {
            System.out.println("[WaitingLine REFUSED] " + visitor.getName()
                    + " (ID " + visitor.getId() + ", Height " + visitor.getHeightCm()
                    + "cm) does not meet minimum height " + minHeightCm + "cm for Ride '" + getName() + "'.");
            return false;
        }
        return super.joinWaitingLine(visitor);
    }

    /** Rides run only when open from inspection and with at least one waiting visitor. */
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

    @Override
    public String getAttractionType() { return "Ride"; }

    /** Package-private helper used by ParkIO to restore inspection state. */
    void restoreInspectionState(boolean closed, String report) {
        this.closedForInspection = closed;
        this.lastInspectionReport = (report == null || report.isEmpty()) ? "Not yet inspected" : report;
    }

    @Override
    public String toString() {
        return super.toString() + " | MinHeight: " + minHeightCm + "cm"
                + " | ClosedForInspection: " + (closedForInspection ? "Yes" : "No")
                + " | Inspection: " + lastInspectionReport;
    }
}
