import java.util.Objects;

/**
 * A person employed by the park. Staff operate attractions and carry out safety
 * inspections.
 *
 * <p>The class owns the inspection workflow: closing the target, recording the
 * outcome and reopening it. Because the parameter is an {@link Inspectable} and
 * not a {@code Ride}, the very same method inspects a ride, a toilet, or any
 * inspectable type added later.</p>
 *
 * @author Xinyang Dong (25258567)
 * @version 1.0
 */
public class Staff extends Person {

    /** What this member of staff does, for example "Ride Supervisor". */
    private String position;

    /** Completed years of service, used when the park reports its team. */
    private int yearsOfService;

    /**
     * Builds a fully specified member of staff.
     *
     * @param id             identifier containing digits only
     * @param name           full name, must not be blank
     * @param age            age in years
     * @param position       job title
     * @param yearsOfService completed years of service, zero or more
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Staff(String id, String name, int age, String position, int yearsOfService) {
        super(id, name, age);
        this.position = requireValidPosition(position);
        this.yearsOfService = requireValidYears(yearsOfService);
    }

    /**
     * Validates and trims a job title.
     *
     * @param position job title to check
     * @return the trimmed job title
     * @throws IllegalArgumentException if it is null or blank
     */
    private static String requireValidPosition(String position) {
        if (position == null || position.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff position must not be blank");
        }
        return position.trim();
    }

    /**
     * Validates completed years of service.
     *
     * @param yearsOfService years to check
     * @return the value unchanged
     * @throws IllegalArgumentException if it is negative
     */
    private static int requireValidYears(int yearsOfService) {
        if (yearsOfService < 0) {
            throw new IllegalArgumentException("Years of service cannot be negative: " + yearsOfService);
        }
        return yearsOfService;
    }

    /**
     * Convenience constructor for a newly hired attendant: no service years
     * recorded yet.
     *
     * @param id       identifier containing digits only
     * @param name     full name, must not be blank
     * @param age      age in years
     * @param position job title
     */
    public Staff(String id, String name, int age, String position) {
        this(id, name, age, position, 0);
    }

    /**
     * @return the job title of this member of staff
     */
    public String getPosition() {
        return position;
    }

    /**
     * Changes the job title of this member of staff.
     *
     * @param position new job title, must not be blank
     * @throws IllegalArgumentException if the position is null or blank
     */
    public void setPosition(String position) {
        this.position = requireValidPosition(position);
    }

    /**
     * @return completed years of service
     */
    public int getYearsOfService() {
        return yearsOfService;
    }

    /**
     * Changes the completed years of service.
     *
     * @param yearsOfService new value, zero or more
     * @throws IllegalArgumentException if the value is negative
     */
    public void setYearsOfService(int yearsOfService) {
        this.yearsOfService = requireValidYears(yearsOfService);
    }

    /**
     * Inspects anything that honours the {@link Inspectable} contract.
     *
     * <p>The object is closed before the finding is recorded and reopened
     * afterwards, so visitors cannot use it in the middle of an inspection. An
     * object that is already closed is not inspected twice, which avoids two
     * overlapping inspections fighting over the same object.</p>
     *
     * @param target the ride, toilet or other inspectable item
     * @param result short description of what the inspection found
     * @throws IllegalArgumentException if the target is null or the result blank
     */
    public void performInspection(Inspectable target, String result) {
        if (target == null) {
            throw new IllegalArgumentException("Cannot inspect a null target");
        }
        if (result == null || result.trim().isEmpty()) {
            throw new IllegalArgumentException("An inspection result must be recorded");
        }
        if (target.isClosed()) {
            System.out.println("[INSPECTION] " + getName() + " cannot inspect " + target.getInspectableName()
                    + ": it is already closed");
            return;
        }

        System.out.println("[INSPECTION] " + getName() + " (staff " + getId() + ", " + position
                + ") starts inspecting " + target.getInspectableName());

        // Close first: nothing may be used until the inspection is finished.
        target.beginInspection();
        System.out.println("[INSPECTION] " + target.getInspectableName()
                + " is now CLOSED and out of service");

        target.recordInspectionResult(this, result.trim());
        System.out.println("[INSPECTION] Result recorded for " + target.getInspectableName()
                + ": " + result.trim());

        target.endInspection();
        System.out.println("[INSPECTION] " + target.getInspectableName()
                + " is OPEN again (last result: " + target.getLastInspectionResult() + ")");
    }

    /**
     * Two staff members are the same employee when their ids match.
     *
     * @param other object to compare with
     * @return true when the other object is a staff member with the same id
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Staff)) {
            return false;
        }
        return getId().equals(((Staff) other).getId());
    }

    /**
     * @return hash code consistent with {@link #equals(Object)}
     */
    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    /**
     * @return "Staff"
     */
    @Override
    public String getRole() {
        return "Staff";
    }

    /**
     * @return every detail of this member of staff in a readable form
     */
    @Override
    public String toString() {
        return super.toString()
                + String.format(", position=%s, yearsOfService=%d", position, yearsOfService);
    }
}