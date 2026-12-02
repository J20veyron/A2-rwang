import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

/**
 * Abstract base class representing a theme park attraction (Ride or Show).
 * Centralises identity, batch capacity, operator assignment, FIFO waiting line
 * (ArrayDeque), visit history (LinkedList), and the synchronized cycle template.
 */
public abstract class Attraction {

    private final int id;
    private String name;
    private int maxCapacity;
    private Staff operator;
    private final Queue<Visitor> waitingLine;
    private final LinkedList<Visitor> visitHistory;
    private int cyclesRun;

    /** Constructs an Attraction with an optional assigned staff operator. */
    protected Attraction(int id, String name, int maxCapacity, Staff operator) {
        if (id <= 0) {
            throw new IllegalArgumentException("Attraction ID must be positive, got: " + id);
        }
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("Max capacity per cycle must be >= 1, got: " + maxCapacity);
        }
        this.id = id;
        this.name = validateCsvText(name, "Attraction name");
        this.maxCapacity = maxCapacity;
        this.operator = operator;
        this.waitingLine = new ArrayDeque<Visitor>();
        this.visitHistory = new LinkedList<Visitor>();
        this.cyclesRun = 0;
    }

    /** Overloaded constructor creating an Attraction with no initial operator. */
    protected Attraction(int id, String name, int maxCapacity) {
        this(id, name, maxCapacity, null);
    }

    /** Validates non-null, non-blank, CSV-delimiter-safe text fields. */
    static String validateCsvText(String raw, String fieldLabel) {
        Objects.requireNonNull(raw, fieldLabel + " cannot be null.");
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldLabel + " cannot be blank.");
        }
        if (trimmed.contains(",") || trimmed.contains(";")) {
            throw new IllegalArgumentException(fieldLabel + " cannot contain ',' or ';': " + trimmed);
        }
        return trimmed;
    }

    public int getId() { return id; }

    public String getName() { return name; }

    /** Updates the attraction name after validation and logs the change. */
    public void setName(String name) {
        String oldName = this.name;
        this.name = validateCsvText(name, "Attraction name");
        System.out.println("[Attraction] Renamed ID " + id + ": '" + oldName + "' -> '" + this.name + "'.");
    }

    public int getMaxCapacity() { return maxCapacity; }

    /** Updates maximum visitors per cycle and logs the change. */
    public void setMaxCapacity(int maxCapacity) {
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("Max capacity must be >= 1, got: " + maxCapacity);
        }
        int oldCap = this.maxCapacity;
        this.maxCapacity = maxCapacity;
        System.out.println("[Attraction] '" + name + "' max capacity updated: " + oldCap + " -> " + this.maxCapacity + ".");
    }

    public Staff getOperator() { return operator; }

    public boolean hasOperator() { return operator != null; }

    /** Assigns a staff member to operate this attraction and logs the assignment. */
    public void assignOperator(Staff staff) {
        Objects.requireNonNull(staff, "Cannot assign a null Staff operator to " + name + ".");
        this.operator = staff;
        System.out.println("[Attraction] Assigned operator " + staff.getName()
                + " (ID " + staff.getId() + ") to " + getAttractionType() + " '" + name + "' (ID " + id + ").");
    }

    /** Removes the currently assigned operator from this attraction. */
    public Staff removeOperator() {
        if (this.operator == null) {
            System.out.println("[Attraction] No operator to remove from '" + name + "' (ID " + id + ").");
            return null;
        }
        Staff removed = this.operator;
        this.operator = null;
        System.out.println("[Attraction] Removed operator " + removed.getName()
                + " (ID " + removed.getId() + ") from '" + name + "' (ID " + id + ").");
        return removed;
    }

    public int getCyclesRun() { return cyclesRun; }

    // --- Part 3: Waiting Line (FIFO Queue backed by ArrayDeque) ---

    /** Adds a visitor to the back of this attraction's FIFO waiting line. */
    public synchronized boolean joinWaitingLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[WaitingLine] Cannot add a null visitor to '" + name + "'.");
            return false;
        }
        // ArrayDeque forbids null elements; explicit check above guards offer().
        boolean added = waitingLine.offer(visitor);
        if (added) {
            System.out.println("[WaitingLine] " + visitor.getName() + " (ID " + visitor.getId()
                    + ") joined the queue for '" + name + "'. Queue size is now " + waitingLine.size() + ".");
        }
        return added;
    }

    /** Removes and returns the next visitor from the front of the waiting line (FIFO). */
    public synchronized Visitor serveNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("[WaitingLine] Cannot serve next visitor: queue for '" + name + "' is empty.");
            return null;
        }
        System.out.println("[WaitingLine] Removed next visitor " + next.getName() + " (ID " + next.getId()
                + ") from '" + name + "' queue. Remaining in queue: " + waitingLine.size() + ".");
        return next;
    }

    /** Displays all visitors waiting in arrival (FIFO) order using an Iterator. */
    public void displayWaitingLine() {
        System.out.println("[WaitingLine] Queue for " + getAttractionType() + " '" + name
                + "' (Total waiting: " + waitingLine.size() + "):");
        if (waitingLine.isEmpty()) {
            System.out.println("  (Queue is currently empty)");
            return;
        }
        Iterator<Visitor> iter = waitingLine.iterator();
        int position = 1;
        while (iter.hasNext()) {
            System.out.println("  #" + position + " -> " + iter.next());
            position++;
        }
    }

    public int getWaitingLineSize() { return waitingLine.size(); }

    public boolean isWaitingLineEmpty() { return waitingLine.isEmpty(); }

    /** Returns a defensive copy of visitors currently waiting in FIFO order. */
    public synchronized List<Visitor> getWaitingLineSnapshot() { return new ArrayList<Visitor>(waitingLine); }

    // --- Part 4: Visit History (LinkedList + Iterator + Comparable/Comparator) ---

    /** Records a served visitor in visit history (repeat visits allowed). */
    public boolean recordVisitorInHistory(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[VisitHistory] Cannot record a null visitor in '" + name + "' history.");
            return false;
        }
        visitHistory.add(visitor);
        System.out.println("[VisitHistory] Recorded " + visitor.getName() + " (ID " + visitor.getId()
                + ") in '" + name + "' history. Total seats served: " + visitHistory.size() + ".");
        return true;
    }

    /** Checks whether a visitor appears in visit history via Visitor.equals(). */
    public boolean hasServedVisitor(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[VisitHistory] Lookup skipped: visitor is null.");
            return false;
        }
        boolean found = visitHistory.contains(visitor);
        System.out.println("[VisitHistory] Check if " + visitor.getName() + " (ID " + visitor.getId()
                + ") appears in '" + name + "' history -> " + (found ? "FOUND" : "NOT FOUND") + ".");
        return found;
    }

    public int getVisitHistoryCount() { return visitHistory.size(); }

    /** Prints and returns total visitors recorded in visit history. */
    public int reportVisitHistoryCount() {
        int count = visitHistory.size();
        System.out.println("[VisitHistory] '" + name + "' total seats served in history: " + count + ".");
        return count;
    }

    /** Traverses and prints visit history using an explicit Iterator. */
    public void displayVisitHistory() {
        System.out.println("[VisitHistory] Visit history for '" + name
                + "' in recorded order (Count: " + visitHistory.size() + "):");
        printVisitorListWithIterator(visitHistory);
    }

    /** Displays a sorted copy of visit history ordered naturally by age (Comparable). */
    public void displayVisitHistoryByAge() {
        List<Visitor> sortedCopy = new ArrayList<Visitor>(visitHistory);
        Collections.sort(sortedCopy);
        System.out.println("[VisitHistory] Visit history for '" + name
                + "' sorted by AGE (ascending, using Comparable):");
        printVisitorListWithIterator(sortedCopy);
    }

    /** Displays a sorted copy of visit history ordered by the given Comparator. */
    public void displayVisitHistoryByOrder(Comparator<Visitor> comparator, String orderTitle) {
        Objects.requireNonNull(comparator, "Comparator cannot be null.");
        List<Visitor> sortedCopy = new ArrayList<Visitor>(visitHistory);
        Collections.sort(sortedCopy, comparator);
        System.out.println("[VisitHistory] Visit history for '" + name + "' sorted by " + orderTitle + ":");
        printVisitorListWithIterator(sortedCopy);
    }

    /** Convenience method sorting visit history by name then ticket type. */
    public void displayVisitHistoryByNameAndTicket() {
        displayVisitHistoryByOrder(new VisitorNameTicketComparator(), "NAME & TICKET TYPE (using Comparator)");
    }

    private void printVisitorListWithIterator(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            System.out.println("  (No visitors recorded yet)");
            return;
        }
        Iterator<Visitor> iter = visitors.iterator();
        int index = 1;
        while (iter.hasNext()) {
            System.out.println("  " + index + ". " + iter.next());
            index++;
        }
    }

    /** Returns a defensive copy of the visit history list. */
    public synchronized List<Visitor> getVisitHistorySnapshot() { return new ArrayList<Visitor>(visitHistory); }

    // --- Part 5 & Part 8: Synchronized Cycle Execution Template ---

    /** Runs a single attraction cycle if all preconditions pass; synchronized for thread safety. */
    public synchronized int runCycle() {
        if (operator == null) {
            System.out.println("[Cycle REFUSED] " + getAttractionType() + " '" + name
                    + "' (ID " + id + ") cannot run: no staff operator is assigned.");
            return -1;
        }
        String refusal = checkCycleSpecificRules();
        if (refusal != null) {
            System.out.println("[Cycle REFUSED] " + getAttractionType() + " '" + name
                    + "' (ID " + id + ") cannot run: " + refusal);
            return -1;
        }

        int servedThisCycle = 0;
        System.out.println("[Cycle START] " + getAttractionType() + " '" + name + "' (ID " + id
                + ") operated by " + operator.getName() + " | Capacity: " + maxCapacity
                + " | Queue before cycle: " + waitingLine.size() + ".");

        while (servedThisCycle < maxCapacity && !waitingLine.isEmpty()) {
            Visitor served = waitingLine.poll();
            if (served != null) {
                visitHistory.add(served);
                servedThisCycle++;
                System.out.println("  -> Served visitor: " + served.getName()
                        + " (ID " + served.getId() + ", Ticket: " + served.getTicketType() + ")");
            }
        }

        cyclesRun++;
        if (servedThisCycle == 0) {
            System.out.println("[Cycle COMPLETE] " + getAttractionType() + " '" + name
                    + "' ran an empty-house cycle! Visitors served: 0 | Total cycles run: " + cyclesRun + ".");
        } else {
            System.out.println("[Cycle COMPLETE] " + getAttractionType() + " '" + name
                    + "' finished cycle #" + cyclesRun + ". Served this cycle: " + servedThisCycle
                    + " | Remaining in queue: " + waitingLine.size()
                    + " | Total history count: " + visitHistory.size() + ".");
        }
        return servedThisCycle;
    }

    /** Subclass hook returning null if permitted to run, or a refusal reason otherwise. */
    protected abstract String checkCycleSpecificRules();

    /** Returns the concrete attraction category label (e.g., "Ride" or "Show"). */
    public abstract String getAttractionType();

    /** Package-private helper used by ParkIO when restoring persisted attraction state. */
    void restoreSnapshot(int savedCyclesRun, List<Visitor> waiting, List<Visitor> history) {
        if (savedCyclesRun < 0) {
            throw new IllegalArgumentException("Cycles run cannot be negative, got: " + savedCyclesRun);
        }
        this.cyclesRun = savedCyclesRun;
        this.waitingLine.clear();
        if (waiting != null) {
            for (int i = 0; i < waiting.size(); i++) {
                if (waiting.get(i) != null) {
                    this.waitingLine.offer(waiting.get(i));
                }
            }
        }
        this.visitHistory.clear();
        if (history != null) {
            for (int i = 0; i < history.size(); i++) {
                if (history.get(i) != null) {
                    this.visitHistory.add(history.get(i));
                }
            }
        }
    }

    @Override
    public String toString() {
        String opInfo = (operator == null) ? "Unassigned" : operator.getName() + " (ID " + operator.getId() + ")";
        return "[" + getAttractionType() + "] ID: " + id + " | Name: " + name
                + " | Max/Cycle: " + maxCapacity + " | Operator: " + opInfo
                + " | Queue: " + waitingLine.size() + " | Served: " + visitHistory.size()
                + " | Cycles: " + cyclesRun;
    }
}
