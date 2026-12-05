import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Saves a park to a text file and loads it back again.
 *
 * <p>One record per line, values separated by a vertical bar. Each line starts
 * with a record type, which is what lets a single file hold several kinds of
 * object:</p>
 * <pre>
 * PARK|name
 * STAFF|id|name|age|position|yearsOfService
 * VISITOR|id|name|age|ticketType|loyaltyPoints
 * RIDE|id|name|capacityPerCycle|topSpeed|operatorId|cycles|OPEN or CLOSED
 * SHOW|id|name|capacityPerCycle|duration|operatorId|cycles
 * WAITING|attractionId|visitorId
 * HISTORY|attractionId|visitorId
 * </pre>
 *
 * <p>Why one file rather than one file per attraction? The park is restored as a
 * whole, the amount of data in a single day is small, and one file keeps the
 * save and load logic in one place with a single point of failure that is easy to
 * report. The waiting-line and history records refer to attractions and visitors
 * by id, so the file stays readable and nothing is written twice.</p>
 *
 * <p>Error handling: every read and write is inside a try-with-resources block,
 * so the reader or writer is closed whether the operation succeeds or fails.
 * A missing file, an unreadable file and a malformed line are each reported and
 * handled - a bad line is skipped so that one damaged record does not cost the
 * rest of the park's data.</p>
 *
 * @author Xinyang Dong (25258567)
 * @version 1.0
 */
public class ParkFileManager {

    /** Separator between the values of one record. */
    private static final String DELIMITER = "|";

    /**
     * Utility class: never instantiated.
     */
    private ParkFileManager() {
    }

    /**
     * Writes the park - its name, the staff who operate the attractions, the
     * visitors waiting in each line, the visitors already served and the state
     * of every attraction - to a text file.
     *
     * @param park     the park to save
     * @param fileName the file to write
     * @return true when the file was written completely, false when writing
     *         failed
     */
    public static boolean savePark(Park park, String fileName) {
        if (park == null || fileName == null || fileName.trim().isEmpty()) {
            System.out.println("[BACKUP] Save failed: no park or no file name was supplied");
            return false;
        }

        // Only the people the park actually refers to need to be stored: the
        // operators, the visitors still waiting and the visitors already served.
        Set<Staff> staffToSave = new LinkedHashSet<>();
        Set<Visitor> visitorsToSave = new LinkedHashSet<>();
        for (Attraction attraction : park.getAttractions()) {
            if (attraction.getOperator() != null) {
                staffToSave.add(attraction.getOperator());
            }
            visitorsToSave.addAll(attraction.getWaitingVisitors());
            visitorsToSave.addAll(attraction.getVisitHistory());
        }

        // try-with-resources closes the writer on success and on failure.
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("PARK" + DELIMITER + park.getName());
            writer.newLine();

            for (Staff staff : staffToSave) {
                writer.write(String.join(DELIMITER, "STAFF", staff.getId(), staff.getName(),
                        String.valueOf(staff.getAge()), staff.getPosition(),
                        String.valueOf(staff.getYearsOfService())));
                writer.newLine();
            }

            for (Visitor visitor : visitorsToSave) {
                writer.write(String.join(DELIMITER, "VISITOR", visitor.getId(), visitor.getName(),
                        String.valueOf(visitor.getAge()), visitor.getTicketType(),
                        String.valueOf(visitor.getLoyaltyPoints())));
                writer.newLine();
            }

            for (Attraction attraction : park.getAttractions()) {
                String operatorId = attraction.getOperator() == null ? "NONE" : attraction.getOperator().getId();
                if (attraction instanceof Ride) {
                    Ride ride = (Ride) attraction;
                    writer.write(String.join(DELIMITER, "RIDE", ride.getId(), ride.getName(),
                            String.valueOf(ride.getCapacityPerCycle()), String.valueOf(ride.getTopSpeedKph()),
                            operatorId, String.valueOf(ride.getCycleCount()),
                            ride.isClosed() ? "CLOSED" : "OPEN"));
                } else if (attraction instanceof Show) {
                    Show show = (Show) attraction;
                    writer.write(String.join(DELIMITER, "SHOW", show.getId(), show.getName(),
                            String.valueOf(show.getCapacityPerCycle()),
                            String.valueOf(show.getDurationMinutes()), operatorId,
                            String.valueOf(show.getCycleCount())));
                }
                writer.newLine();
            }

            for (Attraction attraction : park.getAttractions()) {
                for (Visitor visitor : attraction.getWaitingVisitors()) {
                    writer.write(String.join(DELIMITER, "WAITING", attraction.getId(), visitor.getId()));
                    writer.newLine();
                }
                for (Visitor visitor : attraction.getVisitHistory()) {
                    writer.write(String.join(DELIMITER, "HISTORY", attraction.getId(), visitor.getId()));
                    writer.newLine();
                }
            }

            System.out.println("[BACKUP] Saved " + park.getAttractions().size() + " attraction(s), "
                    + staffToSave.size() + " staff member(s) and " + visitorsToSave.size()
                    + " visitor(s) to " + new File(fileName).getAbsolutePath());
            return true;
        } catch (IOException e) {
            System.out.println("[BACKUP] Could not write the backup file " + fileName + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Reads a park back from a file.
     *
     * @param fileName the file to read
     * @return the restored park, or null when the file is missing or cannot be
     *         read at all
     */
    public static Park loadPark(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            System.out.println("[RESTORE] Restore failed: no file name was supplied");
            return null;
        }

        File file = new File(fileName);
        if (!file.exists()) {
            System.out.println("[RESTORE] Restore failed: the backup file " + fileName + " does not exist");
            return null;
        }
        if (!file.isFile() || !file.canRead()) {
            System.out.println("[RESTORE] Restore failed: " + fileName + " cannot be read");
            return null;
        }

        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
            System.out.println("[RESTORE] Read " + lines.size() + " line(s) from "
                    + file.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("[RESTORE] Could not read the backup file " + fileName + ": " + e.getMessage());
            return null;
        }

        Map<String, Staff> staffById = new HashMap<>();
        Map<String, Visitor> visitorsById = new HashMap<>();
        Map<String, Attraction> attractionsById = new LinkedHashMap<>();
        Map<String, String> operatorIds = new HashMap<>();
        List<String[]> waitingRecords = new ArrayList<>();
        List<String[]> historyRecords = new ArrayList<>();
        String parkName = "Restored Park";
        int skippedRecords = 0;

        // First pass: people, attractions and the references between them.
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index).trim();
            int lineNumber = index + 1;
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\|", -1);
            try {
                switch (parts[0]) {
                    case "PARK":
                        requireFieldCount(parts, 2, "PARK");
                        parkName = parts[1];
                        break;
                    case "STAFF":
                        requireFieldCount(parts, 6, "STAFF");
                        Staff staff = new Staff(parts[1], parts[2], Integer.parseInt(parts[3]),
                                parts[4], Integer.parseInt(parts[5]));
                        staffById.put(staff.getId(), staff);
                        break;
                    case "VISITOR":
                        requireFieldCount(parts, 6, "VISITOR");
                        Visitor visitor = new Visitor(parts[1], parts[2], Integer.parseInt(parts[3]),
                                parts[4], Integer.parseInt(parts[5]));
                        visitorsById.put(visitor.getId(), visitor);
                        break;
                    case "RIDE":
                        requireFieldCount(parts, 8, "RIDE");
                        Ride ride = new Ride(parts[1], parts[2], Integer.parseInt(parts[3]),
                                Integer.parseInt(parts[4]));
                        ride.restoreCycleCount(Integer.parseInt(parts[6]));
                        ride.restoreClosedState("CLOSED".equalsIgnoreCase(parts[7]));
                        attractionsById.put(ride.getId(), ride);
                        operatorIds.put(ride.getId(), parts[5]);
                        break;
                    case "SHOW":
                        requireFieldCount(parts, 7, "SHOW");
                        Show show = new Show(parts[1], parts[2], Integer.parseInt(parts[3]),
                                Integer.parseInt(parts[4]));
                        show.restoreCycleCount(Integer.parseInt(parts[6]));
                        attractionsById.put(show.getId(), show);
                        operatorIds.put(show.getId(), parts[5]);
                        break;
                    case "WAITING":
                    case "HISTORY":
                        requireFieldCount(parts, 3, parts[0]);
                        // Kept for the second pass, when every visitor is known.
                        if ("WAITING".equals(parts[0])) {
                            waitingRecords.add(parts);
                        } else {
                            historyRecords.add(parts);
                        }
                        break;
                    default:
                        throw new IllegalArgumentException("unknown record type \"" + parts[0] + "\"");
                }
            } catch (IllegalArgumentException e) {
                // NumberFormatException is caught here too, since it extends
                // IllegalArgumentException. One bad line does not stop the load.
                skippedRecords++;
                System.out.println("[RESTORE] Skipped malformed line " + lineNumber + " (" + line
                        + "): " + e.getMessage());
            }
        }

        Park park = new Park(parkName);
        for (Attraction attraction : attractionsById.values()) {
            try {
                park.registerAttraction(attraction);
            } catch (IllegalArgumentException e) {
                skippedRecords++;
                System.out.println("[RESTORE] Could not register attraction " + attraction.getId()
                        + ": " + e.getMessage());
            }
        }

        // Reconnect operators now that every staff record has been read.
        for (Attraction attraction : attractionsById.values()) {
            String operatorId = operatorIds.get(attraction.getId());
            if (operatorId == null || "NONE".equals(operatorId)) {
                continue;
            }
            Staff operator = staffById.get(operatorId);
            if (operator == null) {
                System.out.println("[RESTORE] Warning: operator " + operatorId + " for attraction "
                        + attraction.getId() + " was not found in the backup - left unstaffed");
                continue;
            }
            attraction.assignOperator(operator);
        }

        // Second pass: rebuild each waiting line and each history, in order.
        int restoredWaiting = 0;
        int restoredHistory = 0;
        for (String[] record : waitingRecords) {
            Attraction attraction = attractionsById.get(record[1]);
            Visitor visitor = visitorsById.get(record[2]);
            if (attraction == null || visitor == null) {
                skippedRecords++;
                System.out.println("[RESTORE] Skipped WAITING record for attraction " + record[1]
                        + " / visitor " + record[2] + ": unknown id");
                continue;
            }
            attraction.addToWaitingLine(visitor);
            restoredWaiting++;
        }
        for (String[] record : historyRecords) {
            Attraction attraction = attractionsById.get(record[1]);
            Visitor visitor = visitorsById.get(record[2]);
            if (attraction == null || visitor == null) {
                skippedRecords++;
                System.out.println("[RESTORE] Skipped HISTORY record for attraction " + record[1]
                        + " / visitor " + record[2] + ": unknown id");
                continue;
            }
            attraction.recordVisitorInHistory(visitor);
            restoredHistory++;
        }

        System.out.println("[RESTORE] Restored " + park.getName() + " with " + park.getAttractionCount()
                + " attraction(s), " + restoredWaiting + " waiting visitor(s) and " + restoredHistory
                + " recorded visit(s). Skipped records: " + skippedRecords);
        return park;
    }

    /**
     * Checks that a record has the number of fields its type requires.
     *
     * @param parts       the fields of the record
     * @param expected    the number of fields expected
     * @param recordType  the record type, used in the message
     * @throws IllegalArgumentException when the field count does not match
     */
    private static void requireFieldCount(String[] parts, int expected, String recordType) {
        if (parts.length != expected) {
            throw new IllegalArgumentException(recordType + " record needs " + expected
                    + " fields but has " + parts.length);
        }
    }
}