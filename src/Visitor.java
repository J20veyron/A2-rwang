import java.util.Objects;

/**
 * Represents a theme park visitor who queues for and attends attractions.
 * Implements Comparable (ascending by age) and equals/hashCode by unique numeric ID.
 */
public class Visitor extends Person implements Comparable<Visitor> {

    private static final String DEFAULT_TICKET_TYPE = "Standard";
    private static final int DEFAULT_HEIGHT_CM = 165;
    private static final int MIN_HEIGHT_CM = 50;
    private static final int MAX_HEIGHT_CM = 250;

    private String ticketType;
    private int heightCm;

    /** Constructs a Visitor with explicit ticket type and height in centimetres. */
    public Visitor(int id, String name, int age, String ticketType, int heightCm) {
        super(id, name, age);
        this.ticketType = validateCsvText(ticketType, "Ticket type");
        this.heightCm = validateHeightCm(heightCm);
    }

    /** Overloaded constructor defaulting heightCm to 165 cm. */
    public Visitor(int id, String name, int age, String ticketType) {
        this(id, name, age, ticketType, DEFAULT_HEIGHT_CM);
    }

    /** Overloaded constructor defaulting ticketType to "Standard" and heightCm to 165 cm. */
    public Visitor(int id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE, DEFAULT_HEIGHT_CM);
    }

    private static int validateHeightCm(int candidateHeight) {
        if (candidateHeight < MIN_HEIGHT_CM || candidateHeight > MAX_HEIGHT_CM) {
            throw new IllegalArgumentException(
                    "Visitor height must be between " + MIN_HEIGHT_CM + " and " + MAX_HEIGHT_CM + " cm, got: " + candidateHeight);
        }
        return candidateHeight;
    }

    public String getTicketType() { return ticketType; }

    /** Updates this visitor's ticket type after validation and logs the change. */
    public void setTicketType(String ticketType) {
        String oldType = this.ticketType;
        this.ticketType = validateCsvText(ticketType, "Ticket type");
        System.out.println("[Visitor] " + getName() + " (ID " + getId()
                + ") ticket updated: '" + oldType + "' -> '" + this.ticketType + "'.");
    }

    public int getHeightCm() { return heightCm; }

    /** Updates this visitor's height after validation and logs the change. */
    public void setHeightCm(int heightCm) {
        int oldHeight = this.heightCm;
        this.heightCm = validateHeightCm(heightCm);
        System.out.println("[Visitor] " + getName() + " (ID " + getId()
                + ") height updated: " + oldHeight + "cm -> " + this.heightCm + "cm.");
    }

    /** Natural ordering for visitors: ascending by age (tie-broken by ID). */
    @Override
    public int compareTo(Visitor other) {
        Objects.requireNonNull(other, "Cannot compare Visitor to null.");
        int ageCmp = Integer.compare(this.getAge(), other.getAge());
        return (ageCmp != 0) ? ageCmp : Integer.compare(this.getId(), other.getId());
    }

    /** Two Visitor objects represent the same person when they share the same numeric ID. */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Visitor)) {
            return false;
        }
        return this.getId() == ((Visitor) obj).getId();
    }

    @Override
    public int hashCode() { return Objects.hash(getId()); }

    @Override
    public String getRoleSummary() { return "Visitor"; }

    @Override
    public String toString() {
        return super.toString() + " | Ticket: " + ticketType + " | Height: " + heightCm + "cm";
    }
}
