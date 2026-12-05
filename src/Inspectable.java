/**
 * The contract shared by everything in the park that a member of staff may
 * inspect for safety.
 *
 * <p>A ride is an attraction, a toilet is a facility, and in the future car
 * parks and first-aid stations will be inspectable too. They have no common
 * ancestor, so inheritance cannot express this relationship - an interface can.
 * {@link Staff#performInspection(Inspectable, String)} only knows this contract,
 * which means new inspectable types can be added without touching the Staff
 * class.</p>
 *
 * <p>The contract deliberately contains nothing about attractions: a toilet has
 * no queue, no operator and no cycles, so those ideas have no place here. What
 * every inspectable thing must be able to do is:</p>
 * <ul>
 *   <li>report a name a human can recognise in the log,</li>
 *   <li>close itself while the inspection is under way,</li>
 *   <li>record the outcome of the inspection,</li>
 *   <li>report whether it is currently closed.</li>
 * </ul>
 *
 * @author Xinyang Dong (25258567)
 * @version 1.0
 */
public interface Inspectable {

    /**
     * @return a readable name used in log messages, for example
     *         "Ride 501 (Thunder Coaster)"
     */
    String getInspectableName();

    /**
     * Closes the object so that it cannot be used while the inspection is
     * under way.
     */
    void beginInspection();

    /**
     * Stores the outcome of the inspection together with the staff member who
     * carried it out.
     *
     * @param inspector the member of staff who performed the inspection
     * @param result    short description of the finding
     */
    void recordInspectionResult(Staff inspector, String result);

    /**
     * Reopens the object once the inspection has finished.
     */
    void endInspection();

    /**
     * @return true while the object is closed for inspection
     */
    boolean isClosed();

    /**
     * @return the most recent inspection outcome, or a message saying that the
     *         object has never been inspected
     */
    String getLastInspectionResult();
}