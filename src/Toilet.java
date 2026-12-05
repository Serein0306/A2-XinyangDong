/**
 * A park facility that visitors use but that is not an attraction: a toilet.
 *
 * <p>It has no queue, no operator and no cycles, so it does not extend
 * {@link Attraction}. It does, however, have to be inspected for cleanliness and
 * safety, so it implements {@link Inspectable} - the same contract a ride
 * honours. This is the point of the interface: a ride and a toilet share no
 * ancestor, yet a member of staff can inspect either one through exactly the
 * same method.</p>
 *
 * @author Xinyang Dong (25258567)
 * @version 1.0
 */
public class Toilet implements Inspectable {

    /** Identifier of the facility, digits only. */
    private final String facilityId;

    /** Where in the park the facility is, for example "Adventure Zone, Block B". */
    private final String location;

    /** True while the facility is closed for an inspection. */
    private boolean closed;

    /** Outcome of the most recent inspection. */
    private String lastInspectionResult = "no inspection recorded";

    /** Member of staff who performed the most recent inspection. */
    private Staff lastInspector;

    /**
     * Builds a toilet facility.
     *
     * @param facilityId identifier containing digits only
     * @param location   description of where the facility is
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Toilet(String facilityId, String location) {
        if (facilityId == null || !facilityId.matches("\\d+")) {
            throw new IllegalArgumentException("Facility id must contain digits only but was: " + facilityId);
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Facility location must not be blank");
        }
        this.facilityId = facilityId;
        this.location = location.trim();
    }

    /**
     * @return the identifier of this facility
     */
    public String getFacilityId() {
        return facilityId;
    }

    /**
     * @return where the facility is in the park
     */
    public String getLocation() {
        return location;
    }

    /**
     * @return a name that identifies this facility in inspection messages
     */
    @Override
    public String getInspectableName() {
        return "Toilet " + facilityId + " (" + location + ")";
    }

    /**
     * Closes the facility so visitors cannot use it during the inspection.
     */
    @Override
    public void beginInspection() {
        closed = true;
    }

    /**
     * Records the finding and who made it.
     *
     * @param inspector the member of staff who inspected the facility
     * @param result    short description of the finding
     */
    @Override
    public void recordInspectionResult(Staff inspector, String result) {
        this.lastInspectionResult = result;
        this.lastInspector = inspector;
    }

    /**
     * Reopens the facility after the inspection.
     */
    @Override
    public void endInspection() {
        closed = false;
    }

    /**
     * @return true while the facility is closed for inspection
     */
    @Override
    public boolean isClosed() {
        return closed;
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
     * @return every detail of this facility
     */
    @Override
    public String toString() {
        return String.format("Toilet %s (%s): open=%b, lastInspection=%s",
                facilityId, location, !closed, lastInspectionResult);
    }
}