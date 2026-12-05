import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The whole park: the collection of all its attractions and the park-wide
 * figures management asks for.
 *
 * <p>Collections used here - and why:</p>
 * <ul>
 *   <li>{@code HashMap<String, Attraction>} maps each identifier straight to its
 *       attraction, so looking one up is a single step instead of walking a
 *       list.</li>
 *   <li>{@code HashSet<Visitor>} is used to unite every visitor the park has
 *       admitted: a set cannot hold the same visitor twice, so counting its size
 *       is all that "distinct visitors" needs.</li>
 *   <li>{@code AtomicInteger} holds the running park-wide total. Several
 *       attractions update it from different threads, and an atomic increment
 *       cannot lose an update the way {@code total = total + served} could.</li>
 * </ul>
 *
 * @author Xinyang Dong (25258567)
 * @version 1.0
 */
public class Park {

    /** Name of the park. */
    private final String name;

    /** Every attraction of the park, keyed by its identifier. */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /** Single park-wide tally of visitors served, shared with every attraction. */
    private final AtomicInteger totalServedParkWide = new AtomicInteger();

    /**
     * Builds an empty park.
     *
     * @param name park name, must not be blank
     * @throws IllegalArgumentException if the name is null or blank
     */
    public Park(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Park name must not be blank");
        }
        this.name = name.trim();
    }

    /**
     * @return the park name
     */
    public String getName() {
        return name;
    }

    /**
     * Adds an attraction to the park. The attraction is connected to the
     * park-wide counter so that every cycle it runs is added to one total.
     *
     * @param attraction the attraction to register, must not be null
     * @throws IllegalArgumentException if the attraction is null or its id is
     *                                  already registered
     */
    public void registerAttraction(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("Cannot register a null attraction");
        }
        if (attractions.containsKey(attraction.getId())) {
            throw new IllegalArgumentException("An attraction with id " + attraction.getId()
                    + " is already registered in " + name);
        }
        attraction.connectToParkCounter(totalServedParkWide);
        attractions.put(attraction.getId(), attraction);
        System.out.println("[PARK] Registered " + attraction.getType() + " " + attraction.getId()
                + " (" + attraction.getName() + ") in " + name + ". Attractions now: "
                + attractions.size());
    }

    /**
     * Looks an attraction up directly by its identifier.
     *
     * @param id the identifier to look for
     * @return the attraction, or null when no attraction has that id
     */
    public Attraction findAttraction(String id) {
        Attraction found = attractions.get(id);
        if (found == null) {
            System.out.println("[PARK] Lookup " + id + ": no attraction with that id in " + name);
        } else {
            System.out.println("[PARK] Lookup " + id + ": found " + found);
        }
        return found;
    }

    /**
     * @return every registered attraction, in no particular order
     */
    public Collection<Attraction> getAttractions() {
        return attractions.values();
    }

    /**
     * @return how many attractions the park holds
     */
    public int getAttractionCount() {
        return attractions.size();
    }

    /**
     * Reports how many seats each attraction has served today. The same visitor
     * attending twice counts as two seats, because each visit is a separate
     * place in the audience.
     */
    public void displaySeatsReport() {
        System.out.println("[PARK] Seats served today at " + name + ":");
        if (attractions.isEmpty()) {
            System.out.println("        (no attractions registered)");
            return;
        }
        for (Map.Entry<String, Attraction> entry : attractions.entrySet()) {
            Attraction attraction = entry.getValue();
            System.out.printf("        %-4s %-22s %-5s seats served: %d%n",
                    entry.getKey(), attraction.getName(), attraction.getType(),
                    attraction.getHistorySize());
        }
    }

    /**
     * Counts the different visitors the park has admitted today. A visitor who
     * attended several attractions, or the same attraction twice, is counted
     * once: the histories are poured into a {@code HashSet}, which uses
     * {@link Visitor#equals(Object)} and {@link Visitor#hashCode()} to keep only
     * one copy of each person.
     *
     * @return the number of distinct visitors served across the whole park
     */
    public int countDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<>();
        for (Attraction attraction : attractions.values()) {
            distinct.addAll(attraction.getVisitHistory());
        }
        System.out.println("[PARK] Distinct visitors admitted today at " + name + ": " + distinct.size());
        return distinct.size();
    }

    /**
     * @return the single park-wide tally of visitors served, kept up to date by
     *         every attraction as it runs
     */
    public int getTotalServedParkWide() {
        return totalServedParkWide.get();
    }

    /**
     * @return the park name and the number of attractions it holds
     */
    @Override
    public String toString() {
        return "Park " + name + " with " + attractions.size() + " attraction(s)";
    }
}