import java.util.Objects;

/**
 * Represents a theme park staff member who can operate attractions and perform safety inspections
 * on any Inspectable object (such as rides or toilets).
 */
public class Staff extends Person {

    /** Minimum legal working age for park staff members. */
    private static final int MIN_STAFF_AGE = 18;

    private String jobTitle;
    private boolean safetyCertified;

    /**
     * Constructs a Staff member with explicit job title and safety certification status.
     *
     * @param id              unique positive numeric staff ID
     * @param name            staff member's full name
     * @param age             staff member's age (must be at least 18)
     * @param jobTitle        role title (e.g., "Ride Operator", "Safety Inspector")
     * @param safetyCertified true if certified to perform safety inspections
     */
    public Staff(int id, String name, int age, String jobTitle, boolean safetyCertified) {
        super(id, name, validateStaffAge(age));
        this.jobTitle = validateJobTitle(jobTitle);
        this.safetyCertified = safetyCertified;
    }

    /**
     * Overloaded constructor defaulting safetyCertified to true via constructor chaining.
     *
     * @param id       unique positive numeric staff ID
     * @param name     staff member's full name
     * @param age      staff member's age (must be at least 18)
     * @param jobTitle role title
     */
    public Staff(int id, String name, int age, String jobTitle) {
        this(id, name, age, jobTitle, true);
    }

    /**
     * Ensures staff members meet the minimum working age requirement.
     *
     * @param age candidate staff age
     * @return validated age
     */
    private static int validateStaffAge(int age) {
        if (age < MIN_STAFF_AGE) {
            throw new IllegalArgumentException(
                    "Staff age must be at least " + MIN_STAFF_AGE + ", got: " + age);
        }
        return age;
    }

    /**
     * Validates a staff member's job title.
     *
     * @param rawTitle candidate job title
     * @return trimmed valid job title
     */
    private static String validateJobTitle(String rawTitle) {
        Objects.requireNonNull(rawTitle, "Staff job title cannot be null.");
        String trimmed = rawTitle.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Staff job title cannot be blank.");
        }
        if (trimmed.contains(",") || trimmed.contains(";")) {
            throw new IllegalArgumentException("Staff job title cannot contain ',' or ';': " + trimmed);
        }
        return trimmed;
    }

    /**
     * Returns this staff member's job title.
     *
     * @return job title
     */
    public String getJobTitle() {
        return jobTitle;
    }

    /**
     * Updates this staff member's job title and logs the change.
     *
     * @param jobTitle new non-blank job title
     */
    public void setJobTitle(String jobTitle) {
        String oldTitle = this.jobTitle;
        this.jobTitle = validateJobTitle(jobTitle);
        System.out.println("[Staff] " + getName() + " job title changed: '" + oldTitle + "' -> '" + this.jobTitle + "'.");
    }

    /**
     * Returns whether this staff member holds safety inspection certification.
     *
     * @return true if safety certified
     */
    public boolean isSafetyCertified() {
        return safetyCertified;
    }

    /**
     * Updates safety certification status and logs the change.
     *
     * @param safetyCertified new certification status
     */
    public void setSafetyCertified(boolean safetyCertified) {
        this.safetyCertified = safetyCertified;
        System.out.println("[Staff] " + getName() + " safetyCertified set to " + safetyCertified + ".");
    }

    /**
     * Begins an inspection on any Inspectable target, closing it so it cannot be used while underway.
     * Requires the staff member to hold safety certification.
     *
     * @param target the Inspectable ride or facility
     * @return true if inspection started, false if staff lacks safety certification
     */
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

    /**
     * Completes an inspection on an Inspectable target and records the inspection outcome.
     * Requires the staff member to hold safety certification.
     *
     * @param target the Inspectable ride or facility
     * @param passed true if the target passed safety checks (allowing reopening)
     * @param notes  concise inspection notes
     * @return true if outcome was recorded, false if staff lacks safety certification
     */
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

    /**
     * Performs an end-to-end safety inspection on any Inspectable object: closes it during inspection,
     * displays its closed mid-inspection state, and then records the outcome.
     *
     * @param target the Inspectable ride or facility
     * @param passed true if safety checks passed
     * @param notes  inspection notes
     * @return true if inspection succeeded, false if staff lacks safety certification
     */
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

    /**
     * Returns the role summary for a staff member.
     *
     * @return "Staff"
     */
    @Override
    public String getRoleSummary() {
        return "Staff";
    }

    /**
     * Returns a formatted string containing all staff details.
     *
     * @return formatted staff description
     */
    @Override
    public String toString() {
        return super.toString()
                + " | Job Title: " + jobTitle
                + " | Safety Certified: " + (safetyCertified ? "Yes" : "No");
    }
}
