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
 * Abstract base class representing a theme park attraction (such as a Ride or a Show).
 * Centralises shared identity, batch capacity, assigned staff operator, FIFO waiting line
 * (ArrayDeque), visit history (LinkedList), and the cycle execution template.
 */
public abstract class Attraction {

    private final int id;
    private String name;
    private int maxCapacity;
    private Staff operator;
    private final Queue<Visitor> waitingLine;
    private final LinkedList<Visitor> visitHistory;
    private int cyclesRun;

    /**
     * Constructs an Attraction with an assigned staff operator.
     *
     * @param id          unique positive numeric attraction identifier
     * @param name        attraction name (non-blank, free of ',' and ';')
     * @param maxCapacity maximum number of visitors admitted per cycle (>= 1)
     * @param operator    optional initial staff operator (may be null)
     */
    protected Attraction(int id, String name, int maxCapacity, Staff operator) {
        if (id <= 0) {
            throw new IllegalArgumentException("Attraction ID must be positive, got: " + id);
        }
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("Max capacity per cycle must be >= 1, got: " + maxCapacity);
        }
        this.id = id;
        this.name = validateAttractionName(name);
        this.maxCapacity = maxCapacity;
        this.operator = operator;
        this.waitingLine = new ArrayDeque<Visitor>();
        this.visitHistory = new LinkedList<Visitor>();
        this.cyclesRun = 0;
    }

    /**
     * Overloaded constructor creating an Attraction with no initial operator assigned.
     *
     * @param id          unique positive numeric attraction identifier
     * @param name        attraction name
     * @param maxCapacity maximum visitors per cycle (>= 1)
     */
    protected Attraction(int id, String name, int maxCapacity) {
        this(id, name, maxCapacity, null);
    }

    /**
     * Validates an attraction name so it is non-null, non-blank, and safe for CSV serialization.
     *
     * @param rawName candidate attraction name
     * @return trimmed valid name
     */
    private static String validateAttractionName(String rawName) {
        Objects.requireNonNull(rawName, "Attraction name cannot be null.");
        String trimmed = rawName.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Attraction name cannot be blank.");
        }
        if (trimmed.contains(",") || trimmed.contains(";")) {
            throw new IllegalArgumentException("Attraction name cannot contain ',' or ';': " + trimmed);
        }
        return trimmed;
    }

    /** Returns the unique numeric identifier of this attraction. */
    public int getId() {
        return id;
    }

    /** Returns the display name of this attraction. */
    public String getName() {
        return name;
    }

    /**
     * Updates the attraction name after validation and logs the change.
     *
     * @param name new valid attraction name
     */
    public void setName(String name) {
        String oldName = this.name;
        this.name = validateAttractionName(name);
        System.out.println("[Attraction] Renamed ID " + id + ": '" + oldName + "' -> '" + this.name + "'.");
    }

    /** Returns the maximum number of visitors served per cycle. */
    public int getMaxCapacity() {
        return maxCapacity;
    }

    /**
     * Updates the maximum number of visitors per cycle and logs the change.
     *
     * @param maxCapacity new capacity (>= 1)
     */
    public void setMaxCapacity(int maxCapacity) {
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("Max capacity must be >= 1, got: " + maxCapacity);
        }
        int oldCap = this.maxCapacity;
        this.maxCapacity = maxCapacity;
        System.out.println("[Attraction] '" + name + "' max capacity updated: " + oldCap + " -> " + this.maxCapacity + ".");
    }

    /** Returns the currently assigned staff operator, or null if unassigned. */
    public Staff getOperator() {
        return operator;
    }

    /** Returns true if a staff operator is currently assigned to this attraction. */
    public boolean hasOperator() {
        return operator != null;
    }

    /**
     * Assigns a staff member to operate this attraction and logs the assignment.
     *
     * @param staff staff member to assign (cannot be null)
     */
    public void assignOperator(Staff staff) {
        Objects.requireNonNull(staff, "Cannot assign a null Staff operator to " + name + ".");
        this.operator = staff;
        System.out.println("[Attraction] Assigned operator " + staff.getName()
                + " (ID " + staff.getId() + ") to " + getAttractionType() + " '" + name + "' (ID " + id + ").");
    }

    /**
     * Removes the currently assigned operator from this attraction and logs the outcome.
     *
     * @return the removed Staff member, or null if none was assigned
     */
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

    /** Returns the total number of cycles this attraction has completed today. */
    public int getCyclesRun() {
        return cyclesRun;
    }

    // =========================================================================
    // Part 3: Waiting Line (FIFO Queue backed by ArrayDeque)
    // =========================================================================

    /**
     * Adds a visitor to the back of this attraction's FIFO waiting line.
     *
     * @param visitor visitor joining the queue
     * @return true if the visitor was added, false if visitor was null
     */
    public boolean joinWaitingLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[WaitingLine] Cannot add a null visitor to '" + name + "'.");
            return false;
        }
        // ArrayDeque forbids null elements; explicit null check above protects offer().
        boolean added = waitingLine.offer(visitor);
        if (added) {
            System.out.println("[WaitingLine] " + visitor.getName() + " (ID " + visitor.getId()
                    + ") joined the queue for '" + name + "'. Queue size is now " + waitingLine.size() + ".");
        }
        return added;
    }

    /**
     * Removes and returns the next visitor from the front of the waiting line (FIFO).
     *
     * @return the next Visitor, or null if the waiting line is empty
     */
    public Visitor serveNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("[WaitingLine] Cannot serve next visitor: queue for '" + name + "' is empty.");
            return null;
        }
        System.out.println("[WaitingLine] Removed next visitor " + next.getName() + " (ID " + next.getId()
                + ") from '" + name + "' queue. Remaining in queue: " + waitingLine.size() + ".");
        return next;
    }

    /**
     * Displays all visitors currently waiting in the queue in arrival (FIFO) order using an Iterator.
     */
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
            Visitor v = iter.next();
            System.out.println("  #" + position + " -> " + v);
            position++;
        }
    }

    /** Returns the current number of visitors waiting in the line. */
    public int getWaitingLineSize() {
        return waitingLine.size();
    }

    /** Returns true if no visitors are waiting in the line. */
    public boolean isWaitingLineEmpty() {
        return waitingLine.isEmpty();
    }

    /**
     * Returns a defensive snapshot list of visitors currently waiting in arrival order.
     *
     * @return list copy of queued visitors
     */
    public List<Visitor> getWaitingLineSnapshot() {
        return new ArrayList<Visitor>(waitingLine);
    }

    // =========================================================================
    // Part 4: Visit History (LinkedList + Iterator + Comparable/Comparator)
    // =========================================================================

    /**
     * Records a served visitor in this attraction's visit history.
     * Duplicates are permitted because a visitor may attend an attraction multiple times.
     *
     * @param visitor served visitor to record
     * @return true if recorded, false if null
     */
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

    /**
     * Checks whether a given visitor already appears in this attraction's visit history
     * (relying on Visitor.equals).
     *
     * @param visitor visitor to look up
     * @return true if present in visit history
     */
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

    /** Returns the total number of visit entries ("seats served") recorded in history. */
    public int getVisitHistoryCount() {
        return visitHistory.size();
    }

    /**
     * Prints and returns the total number of visitors recorded in this attraction's history.
     *
     * @return history count
     */
    public int reportVisitHistoryCount() {
        int count = visitHistory.size();
        System.out.println("[VisitHistory] '" + name + "' total seats served in history: " + count + ".");
        return count;
    }

    /**
     * Traverses and prints every visitor in visit history using an explicit Iterator.
     */
    public void displayVisitHistory() {
        System.out.println("[VisitHistory] Visit history for '" + name
                + "' in recorded order (Count: " + visitHistory.size() + "):");
        printVisitorListWithIterator(visitHistory);
    }

    /**
     * Displays a sorted copy of the visit history ordered naturally by visitor age (Comparable).
     */
    public void displayVisitHistoryByAge() {
        List<Visitor> sortedCopy = new ArrayList<Visitor>(visitHistory);
        Collections.sort(sortedCopy);
        System.out.println("[VisitHistory] Visit history for '" + name
                + "' sorted by AGE (ascending, using Comparable):");
        printVisitorListWithIterator(sortedCopy);
    }

    /**
     * Displays a sorted copy of the visit history ordered by the given Comparator.
     *
     * @param comparator comparator defining an independent ordering
     * @param orderTitle descriptive label for console output
     */
    public void displayVisitHistoryByOrder(Comparator<Visitor> comparator, String orderTitle) {
        Objects.requireNonNull(comparator, "Comparator cannot be null.");
        List<Visitor> sortedCopy = new ArrayList<Visitor>(visitHistory);
        Collections.sort(sortedCopy, comparator);
        System.out.println("[VisitHistory] Visit history for '" + name + "' sorted by " + orderTitle + ":");
        printVisitorListWithIterator(sortedCopy);
    }

    /**
     * Convenience method displaying visit history ordered by name then ticket type
     * using VisitorNameTicketComparator.
     */
    public void displayVisitHistoryByNameAndTicket() {
        displayVisitHistoryByOrder(new VisitorNameTicketComparator(), "NAME & TICKET TYPE (using Comparator)");
    }

    /**
     * Helper method using the Iterator interface uniformly across any List of Visitors.
     *
     * @param visitors list to print
     */
    private void printVisitorListWithIterator(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            System.out.println("  (No visitors recorded yet)");
            return;
        }
        Iterator<Visitor> iter = visitors.iterator();
        int index = 1;
        while (iter.hasNext()) {
            Visitor v = iter.next();
            System.out.println("  " + index + ". " + v);
            index++;
        }
    }

    /**
     * Returns a defensive snapshot copy of the visit history list.
     *
     * @return list copy of served visitors
     */
    public List<Visitor> getVisitHistorySnapshot() {
        return new ArrayList<Visitor>(visitHistory);
    }

    // =========================================================================
    // Part 5 & Part 8: Cycle Execution Template (synchronized for concurrency)
    // =========================================================================

    /**
     * Runs a single cycle of this attraction if all preconditions pass.
     * Synchronized to guarantee thread-safe updates to queue, history, and cycle count
     * when multiple threads interact with the attraction.
     *
     * @return number of visitors served in this cycle (>= 0), or -1 if the attraction refused to run
     */
    public synchronized int runCycle() {
        if (operator == null) {
            System.out.println("[Cycle REFUSED] " + getAttractionType() + " '" + name
                    + "' (ID " + id + ") cannot run: no staff operator is assigned.");
            return -1;
        }

        String specificRefusalReason = checkCycleSpecificRules();
        if (specificRefusalReason != null) {
            System.out.println("[Cycle REFUSED] " + getAttractionType() + " '" + name
                    + "' (ID " + id + ") cannot run: " + specificRefusalReason);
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

    /**
     * Subclass hook specifying attraction-specific preconditions before a cycle may run.
     *
     * @return null if the cycle is permitted to run, or a human-readable refusal reason otherwise
     */
    protected abstract String checkCycleSpecificRules();

    /**
     * Returns the concrete attraction category label (e.g., "Ride" or "Show").
     *
     * @return attraction type string
     */
    public abstract String getAttractionType();

    /**
     * Package-private restoration helper used exclusively by ParkIO when restoring saved state.
     * Reconstructs exact cycle count, waiting queue, and history without falsely running cycles.
     *
     * @param savedCyclesRun persisted cycle counter
     * @param waiting        persisted queued visitors in FIFO order
     * @param history        persisted visit history in recorded order
     */
    void restoreSnapshot(int savedCyclesRun, List<Visitor> waiting, List<Visitor> history) {
        if (savedCyclesRun < 0) {
            throw new IllegalArgumentException("Cycles run cannot be negative, got: " + savedCyclesRun);
        }
        this.cyclesRun = savedCyclesRun;
        this.waitingLine.clear();
        if (waiting != null) {
            for (int i = 0; i < waiting.size(); i++) {
                Visitor v = waiting.get(i);
                if (v != null) {
                    this.waitingLine.offer(v);
                }
            }
        }
        this.visitHistory.clear();
        if (history != null) {
            for (int i = 0; i < history.size(); i++) {
                Visitor v = history.get(i);
                if (v != null) {
                    this.visitHistory.add(v);
                }
            }
        }
    }

    /**
     * Returns a formatted summary of this attraction.
     *
     * @return readable attraction status
     */
    @Override
    public String toString() {
        String operatorInfo = (operator == null) ? "Unassigned" : operator.getName() + " (ID " + operator.getId() + ")";
        return "[" + getAttractionType() + "] ID: " + id
                + " | Name: " + name
                + " | Max/Cycle: " + maxCapacity
                + " | Operator: " + operatorInfo
                + " | Queue: " + waitingLine.size()
                + " | Served: " + visitHistory.size()
                + " | Cycles: " + cyclesRun;
    }
}
