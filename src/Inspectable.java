/**
 * Contract for any park attraction or facility that must undergo safety inspections by staff
 * (such as mechanical Rides and standalone Toilets, but not Shows).
 * Contains only inspection lifecycle operations, keeping attraction-specific behaviour separate.
 */
public interface Inspectable {

    /**
     * Returns the display name of this inspectable attraction or facility.
     *
     * @return inspectable item name
     */
    String getInspectableName();

    /**
     * Marks this item as closed while a safety inspection is underway.
     */
    void closeForInspection();

    /**
     * Records the result of a safety inspection and updates closure status accordingly.
     *
     * @param inspectorName name of the staff member who carried out the inspection
     * @param passed        true if safety checks passed and the item may reopen
     * @param notes         summary notes of the inspection findings
     */
    void recordInspection(String inspectorName, boolean passed, String notes);

    /**
     * Indicates whether this item is currently closed for or due to an inspection.
     *
     * @return true if closed and unavailable for visitors
     */
    boolean isClosedForInspection();

    /**
     * Returns a human-readable summary of the latest inspection status.
     *
     * @return inspection status report
     */
    String getInspectionStatus();
}
