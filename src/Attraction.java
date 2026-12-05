import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The shared backbone of every attraction in the park.
 *
 * <p>A ride and a show are very different experiences, but they are operated in
 * exactly the same way: both have an identifier, a name, a waiting line, a
 * history of the visitors already served, an operator, a batch size and a count
 * of the cycles run today. All of that state, and all of the behaviour that
 * works on it, lives here once, so {@link Ride} and {@link Show} only have to
 * supply the part that really differs: the rule that decides whether a cycle may
 * run.</p>
 *
 * <p>The class is abstract because an attraction that is neither a ride nor a
 * show does not exist in this park. Making it abstract stops anyone creating a
 * "generic attraction" that nobody can describe.</p>
 *
 * <p>Collections used here - and why:</p>
 * <ul>
 *   <li>{@code ArrayDeque} for the waiting line: first in, first out, no fixed
 *       capacity, constant time at the front where visitors are served.</li>
 *   <li>{@code ArrayList} for the visit history: a growable list because the
 *       same visitor may legitimately be served more than once and the history
 *       must keep every visit, including duplicates.</li>
 * </ul>
 *
 * @author Xinyang Dong (25258567)
 * @version 1.0
 */
public abstract class Attraction {

    /** Identifier that is unique across the whole park. Immutable. */
    private final String id;

    /** Display name of the attraction. */
    private final String name;

    /** Maximum number of visitors the attraction serves in one cycle. */
    private final int capacityPerCycle;

    /**
     * Visitors waiting to be served, in arrival order. A deque is used as a
     * queue: join at the tail, serve from the head.
     */
    private final Deque<Visitor> waitingLine = new ArrayDeque<>();

    /**
     * Every visit the attraction has completed today. A list, not a set,
     * because the same visitor may be served several times and each of those
     * visits has to be recorded.
     */
    private final List<Visitor> visitHistory = new ArrayList<>();

    /** Member of staff currently operating the attraction, or null. */
    private Staff operator;

    /** Number of cycles run today, including cycles that served nobody. */
    private int cycleCount;

    /**
     * Park-wide tally of served visitors. Every attraction shares the same
     * object, so an atomic increment here is visible to the whole park. See
     * {@link Park#getTotalServedParkWide()}.
     */
    private AtomicInteger parkWideServed = new AtomicInteger();

    /**
     * Builds the shared part of an attraction.
     *
     * @param id              identifier, digits only, unique in the park
     * @param name            display name, must not be blank
     * @param capacityPerCycle visitors served per cycle, at least one
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected Attraction(String id, String name, int capacityPerCycle) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("Attraction id must contain digits only but was: " + id);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Attraction name must not be blank");
        }
        if (capacityPerCycle < 1) {
            throw new IllegalArgumentException("Capacity per cycle must be at least 1 but was: " + capacityPerCycle);
        }
        this.id = id;
        this.name = name.trim();
        this.capacityPerCycle = capacityPerCycle;
    }

    /**
     * @return the unique identifier of this attraction
     */
    public String getId() {
        return id;
    }

    /**
     * @return the display name of this attraction
     */
    public String getName() {
        return name;
    }

    /**
     * @return how many visitors this attraction serves in one cycle
     */
    public int getCapacityPerCycle() {
        return capacityPerCycle;
    }

    /**
     * @return the kind of attraction, "Ride" or "Show"
     */
    public abstract String getType();

    /**
     * @return the member of staff operating this attraction, or null when
     *         nobody is assigned
     */
    public Staff getOperator() {
        return operator;
    }

    /**
     * Assigns a member of staff to operate this attraction.
     *
     * @param operator the staff member, must not be null
     * @throws IllegalArgumentException if the operator is null
     */
    public void assignOperator(Staff operator) {
        if (operator == null) {
            throw new IllegalArgumentException("An attraction must be assigned a real staff member");
        }
        this.operator = operator;
        System.out.println("[OPERATOR] " + operator.getName() + " (staff " + operator.getId()
                + ") is now operating " + getType() + " " + id + " (" + name + ")");
    }

    /**
     * Removes the current operator, leaving the attraction unstaffed. An
     * unstaffed attraction cannot run a cycle.
     */
    public void removeOperator() {
        if (operator == null) {
            System.out.println("[OPERATOR] " + getType() + " " + id + " has no operator to remove");
            return;
        }
        System.out.println("[OPERATOR] " + operator.getName() + " (staff " + operator.getId()
                + ") has been removed from " + getType() + " " + id + " (" + name + ")");
        this.operator = null;
    }

    /**
     * Adds a visitor to the back of the waiting line.
     *
     * @param visitor the visitor joining the line, must not be null
     * @throws IllegalArgumentException if the visitor is null
     */
    public void addToWaitingLine(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Cannot add a null visitor to the waiting line");
        }
        waitingLine.addLast(visitor);
        System.out.println("[LINE] " + visitor.getName() + " (visitor " + visitor.getId() + ", age "
                + visitor.getAge() + ") joined the line at " + getType() + " " + id + " (" + name
                + "). Waiting: " + waitingLine.size());
    }

    /**
     * Removes and returns the visitor who has waited longest.
     *
     * @return the next visitor to be served, or null when nobody is waiting
     */
    public Visitor removeNextFromWaitingLine() {
        Visitor next = waitingLine.pollFirst();
        if (next == null) {
            System.out.println("[LINE] " + getType() + " " + id + " has nobody waiting, so nobody can be served");
            return null;
        }
        System.out.println("[LINE] Next to be served at " + getType() + " " + id + ": " + next.getName()
                + " (visitor " + next.getId() + "). Still waiting: " + waitingLine.size());
        return next;
    }

    /**
     * Prints everyone waiting, in the order they will be served.
     */
    public void displayWaitingLine() {
        System.out.println("[LINE] Waiting line at " + getType() + " " + id + " (" + name + "), "
                + waitingLine.size() + " visitor(s), in arrival order:");
        if (waitingLine.isEmpty()) {
            System.out.println("        (the line is empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("        " + position + ". " + visitor);
            position++;
        }
    }

    /**
     * Records a completed visit in the history and reports it. Used by the
     * public demonstration; {@link #runCycle()} records visits without the
     * extra line because it reports the whole cycle instead.
     *
     * @param visitor the visitor who was served
     * @throws IllegalArgumentException if the visitor is null
     */
    public void recordVisitorInHistory(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Cannot record a null visitor in the history");
        }
        visitHistory.add(visitor);
        System.out.println("[HISTORY] " + visitor.getName() + " (visitor " + visitor.getId()
                + ") added to the history of " + getType() + " " + id
                + ". History now holds " + visitHistory.size() + " visit(s)");
    }

    /**
     * Checks whether a visitor already appears in the history. Relies on
     * {@link Visitor#equals(Object)}, so the comparison is by identity (id), not
     * by object reference.
     *
     * @param visitor the visitor to look for
     * @return true when this visitor has been served at least once
     */
    public boolean hasServed(Visitor visitor) {
        boolean found = visitor != null && visitHistory.contains(visitor);
        System.out.println("[HISTORY] Has " + getType() + " " + id + " already served "
                + (visitor == null ? "nobody" : visitor.getName() + " (visitor " + visitor.getId() + ")")
                + "? " + (found ? "yes" : "no"));
        return found;
    }

    /**
     * @return the number of visits recorded, which is also the number of
     *         "seats" this attraction has served today
     */
    public int getHistorySize() {
        return visitHistory.size();
    }

    /**
     * @return how many visitors are waiting right now
     */
    public int getWaitingCount() {
        return waitingLine.size();
    }

    /**
     * @return how many cycles this attraction has run today
     */
    public int getCycleCount() {
        return cycleCount;
    }

    /**
     * Restores the cycle count when a park is loaded from a backup.
     *
     * @param cycleCount cycles recorded in the backup, zero or more
     */
    void restoreCycleCount(int cycleCount) {
        if (cycleCount >= 0) {
            this.cycleCount = cycleCount;
        }
    }

    /**
     * Points this attraction at the park-wide counter so every cycle adds to one
     * shared total. Called by {@link Park#registerAttraction(Attraction)}.
     *
     * @param counter the counter owned by the park
     */
    void connectToParkCounter(AtomicInteger counter) {
        if (counter != null) {
            this.parkWideServed = counter;
        }
    }

    /**
     * @return the visitors currently waiting, in arrival order
     */
    public List<Visitor> getWaitingVisitors() {
        return new ArrayList<>(waitingLine);
    }

    /**
     * @return a copy of the visit history, oldest visit first
     */
    public List<Visitor> getVisitHistory() {
        return new ArrayList<>(visitHistory);
    }

    /**
     * Prints the history in the order the visits happened.
     */
    public void displayVisitHistory() {
        System.out.println("[HISTORY] Visit history of " + getType() + " " + id + " (" + name + "), "
                + visitHistory.size() + " visit(s) in service order:");
        if (visitHistory.isEmpty()) {
            System.out.println("        (nothing served yet)");
            return;
        }
        int number = 1;
        for (Visitor visitor : visitHistory) {
            System.out.println("        " + number + ". " + visitor);
            number++;
        }
    }

    /**
     * Prints the history ordered by age, youngest first. The ordering comes from
     * {@link Visitor#compareTo(Visitor)}, so no comparator is needed here.
     */
    public void displayHistoryByAge() {
        List<Visitor> ordered = new ArrayList<>(visitHistory);
        Collections.sort(ordered);
        System.out.println("[HISTORY] Visit history of " + getType() + " " + id
                + " ordered by age (youngest first):");
        printIndexed(ordered);
    }

    /**
     * Prints the history ordered by name and then by age, which is an ordering
     * completely independent of the natural one above. Because the natural order
     * is already "by age", a second ordering needs an explicit
     * {@link Comparator} instead of {@code Comparable}.
     */
    public void displayHistoryByNameThenAge() {
        List<Visitor> ordered = new ArrayList<>(visitHistory);
        Collections.sort(ordered, BY_NAME_THEN_AGE);
        System.out.println("[HISTORY] Visit history of " + getType() + " " + id
                + " ordered by name, then age:");
        printIndexed(ordered);
    }

    /**
     * Comparator used for the second ordering. It is an independent ordering
     * object, so the visitor class keeps its single natural order (by age) and
     * still supports as many extra orderings as the park needs.
     */
    private static final Comparator<Visitor> BY_NAME_THEN_AGE = new Comparator<Visitor>() {
        /**
         * Compares two visitors by name, using age to break ties.
         *
         * @param first  first visitor
         * @param second second visitor
         * @return negative, zero or positive as the first sorts before, the same
         *         as, or after the second
         */
        @Override
        public int compare(Visitor first, Visitor second) {
            int byName = first.getName().compareToIgnoreCase(second.getName());
            if (byName != 0) {
                return byName;
            }
            return Integer.compare(first.getAge(), second.getAge());
        }
    };

    /**
     * Prints a list of visitors with a running number, or a message when the
     * list is empty.
     *
     * @param visitors the visitors to print
     */
    private void printIndexed(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            System.out.println("        (nothing served yet)");
            return;
        }
        int number = 1;
        for (Visitor visitor : visitors) {
            System.out.println("        " + number + ". " + visitor);
            number++;
        }
    }

    /**
     * Runs one cycle of this attraction.
     *
     * <p>This is a template method: the sequence - check the operator, ask the
     * subclass whether it may run, take a batch from the front of the line,
     * record them, count the cycle - is identical for every attraction, so it is
     * written once here. Only the rule itself is delegated to
     * {@link #getBlockingReason()} and {@link #getServiceVerb()}, which each
     * subclass implements. That is why a ride can refuse an empty line while a
     * show performs to an empty house without any duplicated code.</p>
     */
    public final void runCycle() {
        // Step 1: no operator, no service - this is common to every attraction.
        if (operator == null) {
            System.out.println("[CYCLE] " + getType() + " " + id + " (" + name
                    + ") REFUSED to run: no operator is assigned");
            return;
        }

        // Step 2: the subclass supplies its own rule for whether a cycle may run.
        String blockingReason = getBlockingReason();
        if (blockingReason != null) {
            System.out.println("[CYCLE] " + getType() + " " + id + " (" + name
                    + ") REFUSED to run: " + blockingReason);
            return;
        }

        // Step 3: take up to a full batch from the front of the waiting line.
        int served = 0;
        while (served < capacityPerCycle && !waitingLine.isEmpty()) {
            Visitor visitor = waitingLine.pollFirst();
            visitHistory.add(visitor);
            served++;
            System.out.println("[CYCLE] " + getType() + " " + id + " " + getServiceVerb() + " "
                    + visitor.getName() + " (visitor " + visitor.getId() + ", age " + visitor.getAge() + ")");
        }

        // Step 4: an empty batch is still a completed cycle for a show.
        cycleCount++;
        parkWideServed.addAndGet(served);

        System.out.println("[CYCLE] Cycle " + cycleCount + " completed at " + getType() + " " + id
                + " (" + name + "): " + served + " visitor(s) this cycle, " + getWaitingCount()
                + " still waiting, " + visitHistory.size() + " seat(s) served today"
                + (served == 0 ? " - the performance went ahead to an empty house" : ""));
    }

    /**
     * Decides whether this kind of attraction may run a cycle right now. The
     * operator has already been checked by {@link #runCycle()}.
     *
     * @return null when a cycle may run, otherwise the reason it may not
     */
    protected abstract String getBlockingReason();

    /**
     * @return the verb used in the log when a visitor is served, for example
     *         "dispatched" or "admitted"
     */
    protected abstract String getServiceVerb();

    /**
     * @return the identifier, name and type of this attraction
     */
    @Override
    public String toString() {
        return String.format("%s %s (%s): capacity %d, waiting %d, served %d, cycles %d",
                getType(), id, name, capacityPerCycle, waitingLine.size(), visitHistory.size(), cycleCount);
    }
}