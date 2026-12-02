import java.util.Objects;

/**
 * Represents a theme park staff member who operates attractions and performs
 * safety inspections on any Inspectable target (such as rides or toilets).
 */
public class Staff extends Person {

    private static final int MIN_STAFF_AGE = 18;

    private String jobTitle;
    private boolean safetyCertified;

    /** Constructs a Staff member with explicit job title and safety certification status. */
    public Staff(int id, String name, int age, String jobTitle, boolean safetyCertified) {
        super(id, name, validateStaffAge(age));
        this.jobTitle = validateCsvText(jobTitle, "Staff job title");
        this.safetyCertified = safetyCertified;
    }

    /** Overloaded constructor defaulting safetyCertified to true. */
    public Staff(int id, String name, int age, String jobTitle) {
        this(id, name, age, jobTitle, true);
    }

    private static int validateStaffAge(int age) {
        if (age < MIN_STAFF_AGE) {
            throw new IllegalArgumentException("Staff age must be at least " + MIN_STAFF_AGE + ", got: " + age);
        }
        return age;
    }

    public String getJobTitle() { return jobTitle; }

    /** Updates this staff member's job title and logs the change. */
    public void setJobTitle(String jobTitle) {
        String oldTitle = this.jobTitle;
        this.jobTitle = validateCsvText(jobTitle, "Staff job title");
        System.out.println("[Staff] " + getName() + " job title changed: '" + oldTitle + "' -> '" + this.jobTitle + "'.");
    }

    public boolean isSafetyCertified() { return safetyCertified; }

    /** Updates safety certification status and logs the change. */
    public void setSafetyCertified(boolean safetyCertified) {
        this.safetyCertified = safetyCertified;
        System.out.println("[Staff] " + getName() + " safetyCertified set to " + safetyCertified + ".");
    }

    /** Begins an inspection on any Inspectable target; refuses uncertified staff. */
    public boolean startInspection(Inspectable target) {
        Objects.requireNonNull(target, "Cannot start inspection on a null target.");
        if (!safetyCertified) {
            System.out.println("[Inspection REFUSED] Staff " + getName() + " (ID " + getId()
                    + ") is not safety certified to inspect '" + target.getInspectableName() + "'.");
            return false;
        }
        System.out.println("[Inspection] Staff " + getName() + " (ID " + getId()
                + ") starting safety inspection on '" + target.getInspectableName() + "'...");
        target.closeForInspection();
        return true;
    }

    /** Completes an inspection on an Inspectable target and records the outcome. */
    public boolean finishInspection(Inspectable target, boolean passed, String notes) {
        Objects.requireNonNull(target, "Cannot finish inspection on a null target.");
        if (!safetyCertified) {
            System.out.println("[Inspection REFUSED] Staff " + getName() + " (ID " + getId()
                    + ") is not safety certified to record inspection on '" + target.getInspectableName() + "'.");
            return false;
        }
        target.recordInspection(getName(), passed, notes);
        System.out.println("[Inspection] Staff " + getName() + " completed inspection on '"
                + target.getInspectableName() + "' | Outcome: " + (passed ? "PASSED (Reopened)" : "FAILED (Remains Closed)")
                + " | Notes: " + notes);
        return true;
    }

    /** Performs an end-to-end safety inspection: closes, checks status, and records outcome. */
    public boolean performInspection(Inspectable target, boolean passed, String notes) {
        Objects.requireNonNull(target, "Cannot inspect a null target.");
        if (!startInspection(target)) {
            return false;
        }
        System.out.println("[Inspection] Mid-inspection check -> " + target.getInspectableName()
                + " closed? " + target.isClosedForInspection()
                + " | Status: " + target.getInspectionStatus());
        return finishInspection(target, passed, notes);
    }

    @Override
    public String getRoleSummary() { return "Staff"; }

    @Override
    public String toString() {
        return super.toString() + " | Job Title: " + jobTitle
                + " | Safety Certified: " + (safetyCertified ? "Yes" : "No");
    }
}
