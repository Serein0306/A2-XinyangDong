/**
 * A live performance, for example a circus or a stage show.
 *
 * <p>A show has no machinery, so it is not {@link Inspectable}: there is nothing
 * technical to inspect, only performers on a stage. It also runs by a different
 * rule from a ride - the performance goes ahead for whoever is in the audience,
 * even when nobody is waiting, and an empty performance still counts as a
 * completed cycle.</p>
 *
 * @author Xinyang Dong (25258567)
 * @version 1.0
 */
public class Show extends Attraction {

    /** Length of one performance in minutes. */
    private final int durationMinutes;

    /**
     * Builds a show.
     *
     * @param id              identifier, digits only, unique in the park
     * @param name            display name, must not be blank
     * @param capacityPerCycle visitors admitted per performance, at least one
     * @param durationMinutes length of the performance, at least one minute
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Show(String id, String name, int capacityPerCycle, int durationMinutes) {
        super(id, name, capacityPerCycle);
        if (durationMinutes < 1) {
            throw new IllegalArgumentException("Show duration must be at least 1 minute but was: " + durationMinutes);
        }
        this.durationMinutes = durationMinutes;
    }

    /**
     * @return the length of one performance in minutes
     */
    public int getDurationMinutes() {
        return durationMinutes;
    }

    /**
     * A show has no extra reason to wait: once it has an operator a performance
     * can always go ahead. The operator check itself is done by the shared
     * {@link Attraction#runCycle()} template.
     *
     * @return always null, meaning "this attraction may always run"
     */
    @Override
    protected String getBlockingReason() {
        return null;
    }

    /**
     * @return "admitted", the verb a show uses when it serves visitors
     */
    @Override
    protected String getServiceVerb() {
        return "admitted";
    }

    /**
     * @return "Show"
     */
    @Override
    public String getType() {
        return "Show";
    }

    /**
     * @return every detail of this show
     */
    @Override
    public String toString() {
        return super.toString() + String.format(", duration=%d min, inspectable=no", durationMinutes);
    }
}