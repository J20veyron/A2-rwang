import java.util.Objects;

/**
 * Represents a standalone park Toilet facility (not an Attraction).
 * Implements Inspectable so staff can inspect and temporarily close toilets using the same
 * safety-inspection contract as Rides without sharing an inheritance hierarchy with attractions.
 */
public class Toilet implements Inspectable {

    /** Default number of cubicles if none is specified. */
    private static final int DEFAULT_CUBICLE_COUNT = 6;

    private final String facilityId;
    private String location;
    private int cubicleCount;
    private boolean closedForInspection;
    private String lastInspectionReport;

    /**
     * Constructs a Toilet facility with an explicit cubicle count.
     *
     * @param facilityId   unique facility label (e.g., "WC-01")
     * @param location     park zone location description
     * @param cubicleCount number of cubicles (> 0)
     */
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

    /**
     * Overloaded constructor defaulting cubicleCount to 6 via constructor chaining.
     *
     * @param facilityId unique facility label
     * @param location   park zone location description
     */
    public Toilet(String facilityId, String location) {
        this(facilityId, location, DEFAULT_CUBICLE_COUNT);
    }

    /** Validates non-null, non-blank strings for Toilet attributes. */
    private static String validateText(String raw, String fieldLabel) {
        Objects.requireNonNull(raw, fieldLabel + " cannot be null.");
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldLabel + " cannot be blank.");
        }
        return trimmed;
    }

    /** Returns the facility ID. */
    public String getFacilityId() {
        return facilityId;
    }

    /** Returns the park zone location. */
    public String getLocation() {
        return location;
    }

    /** Returns the number of cubicles in this toilet block. */
    public int getCubicleCount() {
        return cubicleCount;
    }

    /**
     * Simulates a visitor attempting to use this toilet facility.
     * Fails with a clear console message if the toilet is currently closed for inspection.
     *
     * @param visitor visitor attempting to enter
     * @return true if accessible, false if closed or visitor is null
     */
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

    /** Returns the inspectable name of this toilet facility. */
    @Override
    public String getInspectableName() {
        return "Toilet " + facilityId + " (" + location + ")";
    }

    /** Marks the toilet as closed while an inspection is underway. */
    @Override
    public void closeForInspection() {
        this.closedForInspection = true;
        this.lastInspectionReport = "Closed - hygiene & safety inspection in progress";
        System.out.println("[Toilet] " + getInspectableName() + " is now CLOSED for inspection.");
    }

    /** Records the inspection result and reopens the toilet if passed. */
    @Override
    public void recordInspection(String inspectorName, boolean passed, String notes) {
        Objects.requireNonNull(inspectorName, "Inspector name cannot be null.");
        String cleanNotes = (notes == null || notes.trim().isEmpty()) ? "Routine hygiene check" : notes.trim();
        this.closedForInspection = !passed;
        this.lastInspectionReport = (passed ? "PASSED" : "FAILED") + " by " + inspectorName + " (" + cleanNotes + ")";
        System.out.println("[Toilet] Recorded inspection on " + getInspectableName() + ": " + lastInspectionReport
                + " | Closed? " + closedForInspection);
    }

    /** Returns true if the toilet is currently closed for inspection. */
    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    /** Returns the latest inspection status summary. */
    @Override
    public String getInspectionStatus() {
        return lastInspectionReport;
    }

    /** Returns a formatted summary of this toilet facility. */
    @Override
    public String toString() {
        return "[Toilet] ID: " + facilityId
                + " | Location: " + location
                + " | Cubicles: " + cubicleCount
                + " | ClosedForInspection: " + (closedForInspection ? "Yes" : "No")
                + " | Inspection: " + lastInspectionReport;
    }
}
