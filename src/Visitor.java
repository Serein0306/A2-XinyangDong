import java.util.Objects;

/**
 * A person who comes to the park to enjoy its attractions.
 *
 * <p>Besides the common person data, a visitor carries details that matter to
 * the park's operation: the kind of ticket they hold and how many loyalty
 * points they have collected.</p>
 *
 * <p>Two design decisions are worth pointing out:</p>
 * <ul>
 *   <li>{@code Comparable<Visitor>} is implemented so a visitor's natural order
 *       is by age. That single line of code is what lets the attraction's visit
 *       history be sorted by age with {@code Collections.sort(...)} without
 *       writing a comparator.</li>
 *   <li>{@code equals} and {@code hashCode} are based on the id only. A visitor
 *       is the same person whenever the ids match, which is exactly what
 *       {@code HashSet} and {@code ArrayList.contains} rely on when the park
 *       counts distinct visitors or checks whether someone is already in a
 *       history.</li>
 * </ul>
 *
 * @author Xinyang Dong (25258567)
 * @version 1.0
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Ticket the visitor is holding, for example DAY_PASS or SEASON_PASS. */
    private String ticketType;

    /** Loyalty points collected so far, never negative. */
    private int loyaltyPoints;

    /**
     * Builds a fully specified visitor.
     *
     * @param id            identifier containing digits only
     * @param name          full name, must not be blank
     * @param age           age in years
     * @param ticketType    ticket the visitor holds
     * @param loyaltyPoints points collected so far, zero or more
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Visitor(String id, String name, int age, String ticketType, int loyaltyPoints) {
        super(id, name, age);
        this.ticketType = requireValidTicketType(ticketType);
        this.loyaltyPoints = requireValidLoyaltyPoints(loyaltyPoints);
    }

    /**
     * Validates and normalises a ticket type.
     *
     * @param ticketType ticket type to check
     * @return the trimmed, upper case ticket type
     * @throws IllegalArgumentException if it is null or blank
     */
    private static String requireValidTicketType(String ticketType) {
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("Ticket type must not be blank");
        }
        return ticketType.trim().toUpperCase();
    }

    /**
     * Validates a loyalty point total.
     *
     * @param loyaltyPoints points to check
     * @return the total unchanged
     * @throws IllegalArgumentException if it is negative
     */
    private static int requireValidLoyaltyPoints(int loyaltyPoints) {
        if (loyaltyPoints < 0) {
            throw new IllegalArgumentException("Loyalty points cannot be negative: " + loyaltyPoints);
        }
        return loyaltyPoints;
    }

    /**
     * Convenience constructor used when the caller does not care about the
     * ticket type: the visitor is given a day pass and no loyalty points.
     *
     * @param id   identifier containing digits only
     * @param name full name, must not be blank
     * @param age  age in years
     */
    public Visitor(String id, String name, int age) {
        this(id, name, age, "DAY_PASS", 0);
    }

    /**
     * @return the ticket type this visitor holds
     */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Changes the ticket type of this visitor.
     *
     * @param ticketType new ticket type, must not be blank
     * @throws IllegalArgumentException if the ticket type is null or blank
     */
    public void setTicketType(String ticketType) {
        this.ticketType = requireValidTicketType(ticketType);
    }

    /**
     * @return the loyalty points collected by this visitor
     */
    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    /**
     * Changes the loyalty points of this visitor.
     *
     * @param loyaltyPoints new total, zero or more
     * @throws IllegalArgumentException if the value is negative
     */
    public void setLoyaltyPoints(int loyaltyPoints) {
        this.loyaltyPoints = requireValidLoyaltyPoints(loyaltyPoints);
    }

    /**
     * Natural ordering of visitors: youngest first. When two visitors are the
     * same age the id breaks the tie, so the ordering is always consistent.
     *
     * @param other the visitor to compare with
     * @return a negative number, zero or a positive number
     */
    @Override
    public int compareTo(Visitor other) {
        int byAge = Integer.compare(getAge(), other.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return getId().compareTo(other.getId());
    }

    /**
     * Two visitors are the same person when their ids match. Name and age are
     * deliberately ignored: the same visitor could be re-entered with a
     * corrected spelling and must still not be counted twice.
     *
     * @param other object to compare with
     * @return true when the other object is a visitor with the same id
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Visitor)) {
            return false;
        }
        Visitor visitor = (Visitor) other;
        return getId().equals(visitor.getId());
    }

    /**
     * Hash code consistent with {@link #equals(Object)}: derived from the id.
     *
     * @return hash code of the identifier
     */
    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    /**
     * @return "Visitor"
     */
    @Override
    public String getRole() {
        return "Visitor";
    }

    /**
     * @return every detail of this visitor in a readable form
     */
    @Override
    public String toString() {
        return super.toString()
                + String.format(", ticket=%s, loyaltyPoints=%d", ticketType, loyaltyPoints);
    }
}