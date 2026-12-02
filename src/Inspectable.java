/**
 * Contract for any park attraction or facility requiring staff safety inspections
 * (such as Rides and standalone Toilets, but not Shows).
 */
public interface Inspectable {

    String getInspectableName();

    void closeForInspection();

    void recordInspection(String inspectorName, boolean passed, String notes);

    boolean isClosedForInspection();

    String getInspectionStatus();
}
