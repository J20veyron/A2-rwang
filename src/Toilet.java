import java.util.Objects;

/**
 * Represents a standalone park Toilet facility (not an Attraction).
 * Implements Inspectable so staff inspect and temporarily close toilets using the same contract as Rides.
 */
public class Toilet implements Inspectable {

    private static final int DEFAULT_CUBICLE_COUNT = 6;

    private final String facilityId;
    private String location;
    private int cubicleCount;
    private boolean closedForInspection;
    private String lastInspectionReport;

    /** Constructs a Toilet facility with an explicit cubicle count. */
    public Toilet(String facilityId, String location, int cubicleCount) {
        this.facilityId = validateText(facilityId, "Facility ID");
        this.location = validateText(location, "Location");
        if (cubicleCount <= 0) {
            throw new IllegalArgumentException("Cubicle count must be positive, got: " + cubicleCount);
        }
        this.cubicleCount = cubicleCount;
        this.closedForInspection = false;
        this.lastInspectionReport = "Not yet inspected";
    }

    /** Overloaded constructor defaulting cubicleCount to 6. */
    public Toilet(String facilityId, String location) {
        this(facilityId, location, DEFAULT_CUBICLE_COUNT);
    }

    private static String validateText(String raw, String fieldLabel) {
        Objects.requireNonNull(raw, fieldLabel + " cannot be null.");
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldLabel + " cannot be blank.");
        }
        return trimmed;
    }

    public String getFacilityId() { return facilityId; }

    public String getLocation() { return location; }

    public int getCubicleCount() { return cubicleCount; }

    /** Simulates a visitor attempting to enter; denies entry while closed for inspection. */
    public boolean useFacility(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[Toilet] Cannot process null visitor at " + getInspectableName() + ".");
            return false;
        }
        if (closedForInspection) {
            System.out.println("[Toilet] Entry DENIED for " + visitor.getName()
                    + ": " + getInspectableName() + " is currently CLOSED (" + lastInspectionReport + ").");
            return false;
        }
        System.out.println("[Toilet] " + visitor.getName() + " used " + getInspectableName() + ".");
        return true;
    }

    @Override
    public String getInspectableName() { return "Toilet " + facilityId + " (" + location + ")"; }

    @Override
    public void closeForInspection() {
        this.closedForInspection = true;
        this.lastInspectionReport = "Closed - hygiene & safety inspection in progress";
        System.out.println("[Toilet] " + getInspectableName() + " is now CLOSED for inspection.");
    }

    @Override
    public void recordInspection(String inspectorName, boolean passed, String notes) {
        Objects.requireNonNull(inspectorName, "Inspector name cannot be null.");
        String cleanNotes = (notes == null || notes.trim().isEmpty()) ? "Routine hygiene check" : notes.trim();
        this.closedForInspection = !passed;
        this.lastInspectionReport = (passed ? "PASSED" : "FAILED") + " by " + inspectorName + " (" + cleanNotes + ")";
        System.out.println("[Toilet] Recorded inspection on " + getInspectableName() + ": " + lastInspectionReport
                + " | Closed? " + closedForInspection);
    }

    @Override
    public boolean isClosedForInspection() { return closedForInspection; }

    @Override
    public String getInspectionStatus() { return lastInspectionReport; }

    @Override
    public String toString() {
        return "[Toilet] ID: " + facilityId + " | Location: " + location + " | Cubicles: " + cubicleCount
                + " | ClosedForInspection: " + (closedForInspection ? "Yes" : "No")
                + " | Inspection: " + lastInspectionReport;
    }
}
