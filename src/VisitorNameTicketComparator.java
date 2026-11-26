import java.util.Comparator;
import java.util.Objects;

/**
 * Standalone Comparator that orders Visitor objects by two attributes independent of age:
 * first alphabetically by name (case-insensitive), then by ticket type (case-insensitive),
 * with ID as a final deterministic tie-breaker.
 */
public class VisitorNameTicketComparator implements Comparator<Visitor> {

    /**
     * Compares two visitors by name, then by ticket type if names are identical.
     *
     * @param v1 first visitor
     * @param v2 second visitor
     * @return negative, zero, or positive integer representing relative order
     */
    @Override
    public int compare(Visitor v1, Visitor v2) {
        Objects.requireNonNull(v1, "First visitor cannot be null.");
        Objects.requireNonNull(v2, "Second visitor cannot be null.");

        int nameCmp = v1.getName().compareToIgnoreCase(v2.getName());
        if (nameCmp != 0) {
            return nameCmp;
        }

        int ticketCmp = v1.getTicketType().compareToIgnoreCase(v2.getTicketType());
        if (ticketCmp != 0) {
            return ticketCmp;
        }

        return Integer.compare(v1.getId(), v2.getId());
    }
}
