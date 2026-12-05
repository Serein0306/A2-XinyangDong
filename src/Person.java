/**
 * Root of the park's people hierarchy. A Person is anything the park records
 * about a human being: both {@link Staff} and {@link Visitor} extend this class.
 *
 * <p>The class is abstract because the park never stores "just a person" - every
 * person is either someone who works there or someone who visits. It holds the
 * state every person has in common (a numeric id, a name, an age) and it owns
 * the rules that keep that state valid, so no subclass has to repeat them.</p>
 *
 * <p>Encapsulation: all fields are private. The id is immutable (a person cannot
 * change identity), while the name and the age can only be changed through
 * setters that reject invalid values. This means an object can never be put
 * into an invalid state from outside the class.</p>
 *
 * @author Xinyang Dong (25258567)
 * @version 1.0
 */
public abstract class Person {

    /** Highest age the park accepts; a simple sanity limit. */
    private static final int MAX_AGE = 120;

    /** Identifier made of digits only. Never changes once the object exists. */
    private final String id;

    /** Full name of the person. */
    private String name;

    /** Age of the person in whole years. */
    private int age;

    /**
     * Builds a person and validates every value it is given.
     *
     * @param id   identifier containing digits only
     * @param name full name, must not be blank
     * @param age  age in years, between 0 and {@value #MAX_AGE}
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected Person(String id, String name, int age) {
        // Validation is done by static helpers rather than by the setters, so
        // no overridable method runs while the object is still being built.
        this.id = requireValidId(id);
        this.name = requireValidName(name);
        this.age = requireValidAge(age);
    }

    /**
     * Validates an identifier.
     *
     * @param id identifier to check
     * @return the identifier unchanged
     * @throws IllegalArgumentException if it is null or contains anything but
     *                                  digits
     */
    private static String requireValidId(String id) {
        if (id == null || !id.matches("\\d+")) {
            throw new IllegalArgumentException("Person id must contain digits only but was: " + id);
        }
        return id;
    }

    /**
     * Validates and trims a name.
     *
     * @param name name to check
     * @return the trimmed name
     * @throws IllegalArgumentException if it is null or blank
     */
    private static String requireValidName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Person name must not be blank");
        }
        return name.trim();
    }

    /**
     * Validates an age.
     *
     * @param age age to check
     * @return the age unchanged
     * @throws IllegalArgumentException if it is outside the accepted range
     */
    private static int requireValidAge(int age) {
        if (age < 0 || age > MAX_AGE) {
            throw new IllegalArgumentException("Age must be between 0 and " + MAX_AGE + " but was: " + age);
        }
        return age;
    }

    /**
     * @return the immutable identifier of this person
     */
    public final String getId() {
        return id;
    }

    /**
     * @return the full name of this person
     */
    public String getName() {
        return name;
    }

    /**
     * Changes the name of this person.
     *
     * @param name new full name, must not be blank
     * @throws IllegalArgumentException if the name is null or blank
     */
    public void setName(String name) {
        this.name = requireValidName(name);
    }

    /**
     * @return the age of this person in years
     */
    public int getAge() {
        return age;
    }

    /**
     * Changes the age of this person.
     *
     * @param age new age, between 0 and {@value #MAX_AGE}
     * @throws IllegalArgumentException if the age is outside that range
     */
    public void setAge(int age) {
        this.age = requireValidAge(age);
    }

    /**
     * Describes the role this person plays in the park.
     *
     * @return a short role description such as "Staff" or "Visitor"
     */
    public abstract String getRole();

    /**
     * Returns every detail of this person on one readable line. Subclasses add
     * their own fields by calling {@code super.toString()}, which is why the
     * method is not final.
     *
     * @return a formatted description of this person
     */
    @Override
    public String toString() {
        return String.format("[%s] id=%s, name=%s, age=%d", getRole(), id, name, age);
    }
}