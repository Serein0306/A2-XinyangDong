/**
 * A mechanical attraction, for example a roller coaster or a merry-go-round.
 *
 * <p>A ride differs from a show in two ways:</p>
 * <ul>
 *   <li>it only runs when there is somebody to serve, and it must also be open,
 *       so its blocking rule is supplied here through
 *       {@link #getBlockingReason()};</li>
 *   <li>it is machinery, so it can be inspected for technical safety. That is
 *       expressed by implementing {@link Inspectable}, which lets a member of
 *       staff close the ride, record a finding and reopen it.</li>
 * </ul>
 *
 * @author Xinyang Dong (25258567)
 * @version 1.0
 */
public class Ride extends Attraction implements Inspectable {

    /** Top speed of the ride in km/h, used for the printed description. */
    private final int topSpeedKph;

    /** True while the ride is closed for a safety inspection. */
    private boolean closedForInspection;

    /** Outcome of the most recent inspection. */
    private String lastInspectionResult = "no inspection recorded";

    /** Member of staff who performed the most recent inspection. */
    private Staff lastInspector;

    /**
     * Builds a ride.
     *
     * @param id              identifier, digits only, unique in the park
     * @param name            display name, must not be blank
     * @param capacityPerCycle visitors dispatched per cycle, at least one
     * @param topSpeedKph     top speed in km/h, zero or more
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Ride(String id, String name, int capacityPerCycle, int topSpeedKph) {
        super(id, name, capacityPerCycle);
        if (topSpeedKph < 0) {
            throw new IllegalArgumentException("Top speed cannot be negative: " + topSpeedKph);
        }
        this.topSpeedKph = topSpeedKph;
    }

    /**
     * @return the top speed of the ride in km/h
     */
    public int getTopSpeedKph() {
        return topSpeedKph;
    }

    /**
     * A ride cannot run while it is closed for inspection, and it will not run
     * for nobody: an empty queue means there is nothing to dispatch.
     *
     * @return null when the ride may run, otherwise the reason it may not
     */
    @Override
    protected String getBlockingReason() {
        if (closedForInspection) {
            return "the ride is CLOSED for a safety inspection";
        }
        if (getWaitingCount() == 0) {
            return "nobody is waiting in the queue";
        }
        return null;
    }

    /**
     * @return "dispatched", the verb a ride uses when it serves visitors
     */
    @Override
    protected String getServiceVerb() {
        return "dispatched";
    }

    /**
     * @return "Ride"
     */
    @Override
    public String getType() {
        return "Ride";
    }

    /**
     * @return a name that identifies this ride in inspection messages
     */
    @Override
    public String getInspectableName() {
        return "Ride " + getId() + " (" + getName() + ")";
    }

    /**
     * Closes the ride so that it cannot dispatch anybody during the inspection.
     */
    @Override
    public void beginInspection() {
        closedForInspection = true;
    }

    /**
     * Records the finding and who made it.
     *
     * @param inspector the member of staff who inspected the ride
     * @param result    short description of the finding
     */
    @Override
    public void recordInspectionResult(Staff inspector, String result) {
        this.lastInspectionResult = result;
        this.lastInspector = inspector;
    }

    /**
     * Reopens the ride after the inspection.
     */
    @Override
    public void endInspection() {
        closedForInspection = false;
    }

    /**
     * @return true while the ride is closed for inspection
     */
    @Override
    public boolean isClosed() {
        return closedForInspection;
    }

    /**
     * @return the last inspection outcome, or a message saying none was recorded
     */
    @Override
    public String getLastInspectionResult() {
        if (lastInspector == null) {
            return lastInspectionResult;
        }
        return lastInspectionResult + " (inspected by " + lastInspector.getName() + ")";
    }

    /**
     * Restores the open or closed state when a park is loaded from a backup.
     *
     * @param closed true when the ride was closed in the backup
     */
    void restoreClosedState(boolean closed) {
        this.closedForInspection = closed;
    }

    /**
     * @return every detail of this ride
     */
    @Override
    public String toString() {
        return super.toString() + String.format(", topSpeed=%d km/h, open=%b, lastInspection=%s",
                topSpeedKph, !closedForInspection, lastInspectionResult);
    }
}