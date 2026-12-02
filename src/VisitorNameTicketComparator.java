import java.util.Comparator;
import java.util.Objects;

/**
 * Standalone Comparator ordering Visitor objects alphabetically by name,
 * then by ticket type, with numeric ID as a deterministic tie-breaker.
 */
public class VisitorNameTicketComparator implements Comparator<Visitor> {

    @Override
    public int compare(Visitor v1, Visitor v2) {
        Objects.requireNonNull(v1, "First visitor cannot be null.");
        Objects.requireNonNull(v2, "Second visitor cannot be null.");
        int nameCmp = v1.getName().compareToIgnoreCase(v2.getName());
        if (nameCmp != 0) {
            return nameCmp;
        }
        int ticketCmp = v1.getTicketType().compareToIgnoreCase(v2.getTicketType());
        return (ticketCmp != 0) ? ticketCmp : Integer.compare(v1.getId(), v2.getId());
    }
}
