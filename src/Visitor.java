import java.util.Objects;

/**
 * Represents a theme park visitor who queues for and attends attractions.
 * Implements Comparable so visitors can be ordered naturally by age, and overrides
 * equals() and hashCode() based on numeric ID so the same visitor is recognised uniquely.
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Default ticket tier when none is provided. */
    private static final String DEFAULT_TICKET_TYPE = "Standard";
    /** Default visitor height in centimetres when none is provided. */
    private static final int DEFAULT_HEIGHT_CM = 165;
    /** Minimum valid visitor height in centimetres. */
    private static final int MIN_HEIGHT_CM = 50;
    /** Maximum valid visitor height in centimetres. */
    private static final int MAX_HEIGHT_CM = 250;

    private String ticketType;
    private int heightCm;

    /**
     * Constructs a Visitor with an explicit ticket type and height.
     *
     * @param id         unique positive numeric visitor ID
     * @param name       visitor's full name
     * @param age        visitor's age
     * @param ticketType ticket category (e.g., "Standard", "VIP", "Express", "Child")
     * @param heightCm   visitor height in centimetres (50 to 250 inclusive)
     */
    public Visitor(int id, String name, int age, String ticketType, int heightCm) {
        super(id, name, age);
        this.ticketType = validateTicketType(ticketType);
        this.heightCm = validateHeightCm(heightCm);
    }

    /**
     * Overloaded constructor defaulting heightCm to 165 cm via constructor chaining.
     *
     * @param id         unique positive numeric visitor ID
     * @param name       visitor's full name
     * @param age        visitor's age
     * @param ticketType ticket category
     */
    public Visitor(int id, String name, int age, String ticketType) {
        this(id, name, age, ticketType, DEFAULT_HEIGHT_CM);
    }

    /**
     * Overloaded constructor defaulting ticketType to "Standard" and heightCm to 165 cm.
     *
     * @param id   unique positive numeric visitor ID
     * @param name visitor's full name
     * @param age  visitor's age
     */
    public Visitor(int id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE, DEFAULT_HEIGHT_CM);
    }

    /**
     * Validates that visitor height is within [50, 250] cm.
     *
     * @param candidateHeight candidate height in centimetres
     * @return valid height
     */
    private static int validateHeightCm(int candidateHeight) {
        if (candidateHeight < MIN_HEIGHT_CM || candidateHeight > MAX_HEIGHT_CM) {
            throw new IllegalArgumentException(
                    "Visitor height must be between " + MIN_HEIGHT_CM + " and " + MAX_HEIGHT_CM + " cm, got: " + candidateHeight);
        }
        return candidateHeight;
    }

    /**
     * Validates that the ticket type is non-null, non-blank, and delimiter-safe.
     *
     * @param rawType candidate ticket type
     * @return trimmed valid ticket type
     */
    private static String validateTicketType(String rawType) {
        Objects.requireNonNull(rawType, "Ticket type cannot be null.");
        String trimmed = rawType.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Ticket type cannot be blank.");
        }
        if (trimmed.contains(",") || trimmed.contains(";")) {
            throw new IllegalArgumentException("Ticket type cannot contain ',' or ';': " + trimmed);
        }
        return trimmed;
    }

    /**
     * Returns this visitor's ticket type.
     *
     * @return ticket type
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Updates this visitor's ticket type after validation and logs the change.
     *
     * @param ticketType new valid ticket type
     */
    public void setTicketType(String ticketType) {
        String oldType = this.ticketType;
        this.ticketType = validateTicketType(ticketType);
        System.out.println("[Visitor] " + getName() + " (ID " + getId()
                + ") ticket updated: '" + oldType + "' -> '" + this.ticketType + "'.");
    }

    /**
     * Returns this visitor's height in centimetres.
     *
     * @return height in cm
     */
    public int getHeightCm() {
        return heightCm;
    }

    /**
     * Updates this visitor's height after validation and logs the change.
     *
     * @param heightCm new valid height in centimetres (50 to 250)
     */
    public void setHeightCm(int heightCm) {
        int oldHeight = this.heightCm;
        this.heightCm = validateHeightCm(heightCm);
        System.out.println("[Visitor] " + getName() + " (ID " + getId()
                + ") height updated: " + oldHeight + "cm -> " + this.heightCm + "cm.");
    }

    /**
     * Natural ordering for visitors: ascending by age (tie-broken by ID for deterministic sorting).
     *
     * @param other another visitor to compare against
     * @return negative, zero, or positive integer as this visitor is younger, equal age, or older
     */
    @Override
    public int compareTo(Visitor other) {
        Objects.requireNonNull(other, "Cannot compare Visitor to null.");
        int ageCmp = Integer.compare(this.getAge(), other.getAge());
        if (ageCmp != 0) {
            return ageCmp;
        }
        return Integer.compare(this.getId(), other.getId());
    }

    /**
     * Two Visitor objects represent the same person if they share the same unique numeric ID.
     *
     * @param obj object to compare
     * @return true if obj is a Visitor with the same ID
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Visitor)) {
            return false;
        }
        Visitor other = (Visitor) obj;
        return this.getId() == other.getId();
    }

    /**
     * Computes hash code solely from unique numeric ID, consistent with equals().
     *
     * @return hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    /**
     * Returns the role summary for a visitor.
     *
     * @return "Visitor"
     */
    @Override
    public String getRoleSummary() {
        return "Visitor";
    }

    /**
     * Returns a formatted string containing all visitor details.
     *
     * @return formatted visitor description
     */
    @Override
    public String toString() {
        return super.toString() + " | Ticket: " + ticketType + " | Height: " + heightCm + "cm";
    }
}
