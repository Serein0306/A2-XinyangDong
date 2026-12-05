import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Entry point of the theme park attraction and visitor management system.
 *
 * <p>The system has no user interface: this class plays the part of the park's
 * staff and visitors by creating objects and calling their methods in a scripted
 * simulation, and the console output it produces is the only window into the
 * running system. The {@code main} method is divided into eight commented
 * sections, one per part of the assessment, and each section can be read on its
 * own.</p>
 *
 * @author Xinyang Dong (25258567)
 * @version 1.0
 */
public class AssignmentTwo {

    /**
     * Runs the scripted simulation of the park, part by part.
     *
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {

        System.out.println("======================================================================");
        System.out.println(" PROG2004 Assessment 2 - Theme Park Attraction and Visitor Management");
        System.out.println(" Xinyang Dong (25258567)");
        System.out.println("======================================================================");

        // ==================================================================
        // PART 1 - MODELLING THE PARK'S PEOPLE
        // Staff and visitors are both people, so both extend Person, which owns
        // the id, name and age plus all of their validation rules.
        // ==================================================================
        System.out.println();
        System.out.println("--- PART 1: THE PARK'S PEOPLE ----------------------------------------");

        Staff supervisor = new Staff("201", "Mia Chen", 34, "Ride Supervisor", 6);
        Staff host = new Staff("202", "Noah Brooks", 27, "Show Host");
        Visitor visitorAva = new Visitor("1001", "Ava Patel", 26, "DAY_PASS", 120);
        Visitor visitorLiam = new Visitor("1002", "Liam Wu", 19, "SEASON_PASS", 310);
        Visitor visitorSofia = new Visitor("1003", "Sofia Rossi", 41, "DAY_PASS", 40);
        Visitor visitorEthan = new Visitor("1004", "Ethan Kim", 19);

        // Printing an object shows every detail: each class overrides toString
        // and calls super.toString(), so nothing is left out.
        System.out.println("Staff and visitors created:");
        System.out.println("  " + supervisor);
        System.out.println("  " + host);
        System.out.println("  " + visitorAva);
        System.out.println("  " + visitorLiam);
        System.out.println("  " + visitorSofia);
        System.out.println("  " + visitorEthan);

        // The Visitor class defines its own natural order (by age), so sorting
        // needs nothing more than Collections.sort(...).
        List<Visitor> visitorsByAge = new ArrayList<>(
                Arrays.asList(visitorAva, visitorLiam, visitorSofia, visitorEthan));
        Collections.sort(visitorsByAge);
        System.out.println("Visitors ordered by age (natural ordering of Visitor):");
        int agePosition = 1;
        for (Visitor visitor : visitorsByAge) {
            System.out.println("  " + agePosition + ". " + visitor.getName() + ", age " + visitor.getAge());
            agePosition++;
        }

        // Two objects that describe the same person are equal even when they are
        // different objects, which is what stops a visitor being counted twice.
        Visitor visitorAvaAgain = new Visitor("1001", "Ava P.", 26, "SEASON_PASS", 130);
        System.out.println("Is a second object for visitor 1001 the same person? "
                + visitorAva.equals(visitorAvaAgain)
                + " (same hash code: " + (visitorAva.hashCode() == visitorAvaAgain.hashCode()) + ")");

        // Invalid data is rejected at the boundary, so an object cannot be built
        // in an invalid state.
        try {
            Visitor invalidVisitor = new Visitor("V-1005", "Broken Record", 20);
            System.out.println("This line should never print: " + invalidVisitor);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid visitor rejected: " + e.getMessage());
        }
        try {
            Visitor invalidAge = new Visitor("1005", "Too Old", 150);
            System.out.println("This line should never print: " + invalidAge);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid age rejected: " + e.getMessage());
        }

        // ==================================================================
        // PART 2 - MODELLING THE PARK'S ATTRACTIONS
        // Ride and Show share the machinery held in the abstract Attraction
        // class; Ride and Toilet share no ancestor but both honour Inspectable.
        // ==================================================================
        System.out.println();
        System.out.println("--- PART 2: ATTRACTIONS, OPERATORS AND INSPECTIONS -------------------");

        Ride coaster = new Ride("501", "Thunder Coaster", 4, 80);
        Show circus = new Show("502", "Starlight Circus", 6, 45);
        Toilet toilet = new Toilet("901", "Adventure Zone, Block B");

        System.out.println("Attractions and facility created:");
        System.out.println("  " + coaster);
        System.out.println("  " + circus);
        System.out.println("  " + toilet);

        // The link to a staff member is a field of Attraction that can be set
        // and cleared, and an attraction without an operator cannot serve.
        coaster.assignOperator(supervisor);
        coaster.assignOperator(host);
        coaster.removeOperator();
        coaster.assignOperator(supervisor);
        circus.assignOperator(host);

        // One method, two unrelated types: performInspection accepts any
        // Inspectable, so the same call works for a ride and for a toilet.
        supervisor.performInspection(coaster, "Brake pads replaced, harness tested");
        System.out.println("Ride open again after inspection? " + !coaster.isClosed()
                + " | last result: " + coaster.getLastInspectionResult());
        supervisor.performInspection(toilet, "Cleaned and supplies restocked");

        // A show is not Inspectable at all - there is no machinery to inspect.
        System.out.println("Is a show inspectable? " + (circus instanceof Inspectable)
                + " (a show is performers on a stage, so it is not)");
        System.out.println("Is a toilet an attraction? " + ((Object) toilet instanceof Attraction)
                + " (a facility, so no)");

        // ==================================================================
        // PART 3 - THE WAITING LINE
        // An ArrayDeque used as a queue: join at the tail, serve from the head.
        // ==================================================================
        System.out.println();
        System.out.println("--- PART 3: THE WAITING LINE -----------------------------------------");

        Ride queueRide = new Ride("503", "River Rapids", 3, 60);
        queueRide.assignOperator(supervisor);

        Visitor queueVisitorOne = new Visitor("1101", "Grace Lee", 31);
        Visitor queueVisitorTwo = new Visitor("1102", "Omar Haddad", 24);
        Visitor queueVisitorThree = new Visitor("1103", "Isla Novak", 45);
        Visitor queueVisitorFour = new Visitor("1104", "Ben Carter", 17);

        queueRide.addToWaitingLine(queueVisitorOne);
        queueRide.addToWaitingLine(queueVisitorTwo);
        queueRide.addToWaitingLine(queueVisitorThree);
        queueRide.addToWaitingLine(queueVisitorFour);
        queueRide.displayWaitingLine();

        // First in, first out: Grace joined first and is served first.
        Visitor servedNext = queueRide.removeNextFromWaitingLine();
        System.out.println("Served next (first in, first out): " + servedNext.getName());
        queueRide.displayWaitingLine();

        // The same call when the line is empty reports the problem instead of
        // throwing an exception or returning a visitor that does not exist.
        Ride emptyQueueRide = new Ride("504", "Ghost Train", 2, 30);
        emptyQueueRide.removeNextFromWaitingLine();

        // ==================================================================
        // PART 4 - THE VISIT HISTORY
        // An ArrayList keeps every visit, including repeat visits by the same
        // visitor. Ordering by age uses Comparable, by name uses a Comparator.
        // ==================================================================
        System.out.println();
        System.out.println("--- PART 4: THE VISIT HISTORY ----------------------------------------");

        Show historyShow = new Show("505", "Dolphin Theatre", 5, 30);
        historyShow.assignOperator(host);

        Visitor historyVisitorOne = new Visitor("1201", "Zara Ali", 28);
        Visitor historyVisitorTwo = new Visitor("1202", "Marco Silva", 35);
        Visitor historyVisitorThree = new Visitor("1203", "Zara Ali", 22);
        Visitor historyVisitorFour = new Visitor("1204", "Ada Chen", 28);

        historyShow.recordVisitorInHistory(historyVisitorOne);
        historyShow.recordVisitorInHistory(historyVisitorTwo);
        historyShow.recordVisitorInHistory(historyVisitorThree);
        historyShow.recordVisitorInHistory(historyVisitorFour);
        // Zara Ali (1201) comes back for a second performance: a repeat visit.
        historyShow.recordVisitorInHistory(historyVisitorOne);

        System.out.println("Visits recorded in the history: " + historyShow.getHistorySize());
        historyShow.hasServed(historyVisitorTwo);

        Visitor notServedYet = new Visitor("1205", "Nina Petrova", 30);
        historyShow.hasServed(notServedYet);

        historyShow.displayVisitHistory();
        historyShow.displayHistoryByAge();
        historyShow.displayHistoryByNameThenAge();

        // ==================================================================
        // PART 5 - OPERATING AN ATTRACTION
        // runCycle() is a template method in Attraction: the sequence is shared,
        // the rule that decides whether a cycle may run belongs to each subclass.
        // ==================================================================
        System.out.println();
        System.out.println("--- PART 5: OPERATING AN ATTRACTION ----------------------------------");

        Ride cycleRide = new Ride("506", "Sky Swing", 2, 45);
        cycleRide.assignOperator(supervisor);
        cycleRide.addToWaitingLine(new Visitor("1301", "Ruby Adams", 23));
        cycleRide.addToWaitingLine(new Visitor("1302", "Kai Tanaka", 29));
        cycleRide.addToWaitingLine(new Visitor("1303", "Lea Fischer", 16));

        System.out.println("Ride before running: " + cycleRide);
        cycleRide.runCycle();
        System.out.println("Ride after one cycle: " + cycleRide);
        cycleRide.runCycle();
        cycleRide.displayWaitingLine();
        cycleRide.displayVisitHistory();
        System.out.println("Cycles run so far: " + cycleRide.getCycleCount());

        // Refusal 1: the queue is empty, so a ride has nothing to dispatch.
        cycleRide.runCycle();

        // Refusal 2: nobody is operating the ride.
        cycleRide.addToWaitingLine(new Visitor("1304", "Hugo Martin", 38));
        cycleRide.removeOperator();
        cycleRide.runCycle();

        // Refusal 3: the ride is closed while an inspection is under way. The
        // staff member closes it at the start of the inspection (Part 2) and
        // reopens it at the end, so here the Inspectable contract is used
        // directly to hold that state for the demonstration.
        cycleRide.assignOperator(supervisor);
        cycleRide.beginInspection();
        System.out.println("Ride closed for inspection? " + cycleRide.isClosed());
        cycleRide.runCycle();
        cycleRide.endInspection();
        System.out.println("Ride closed after the inspection finished? " + cycleRide.isClosed());

        // The same rules for a show: it needs an operator, but it performs even
        // to an empty house, and an empty performance is still a cycle.
        Show emptyHouseShow = new Show("507", "Laser Orchestra", 4, 40);
        System.out.println("Show before running (nobody waiting, no operator): " + emptyHouseShow);
        emptyHouseShow.runCycle();
        emptyHouseShow.assignOperator(host);
        emptyHouseShow.runCycle();
        System.out.println("Show after an empty performance: " + emptyHouseShow);
        emptyHouseShow.addToWaitingLine(new Visitor("1305", "Mia Novak", 21));
        emptyHouseShow.addToWaitingLine(new Visitor("1306", "Tom Reed", 33));
        emptyHouseShow.runCycle();
        System.out.println("Show after a performance with an audience: " + emptyHouseShow);

        // ==================================================================
        // PART 6 - MANAGING THE PARK
        // A HashMap looks an attraction up by id in one step, and a HashSet of
        // every visited visitor gives the count of distinct people.
        // ==================================================================
        System.out.println();
        System.out.println("--- PART 6: MANAGING THE PARK ----------------------------------------");

        Park park = new Park("Sunshine Valley Theme Park");
        Ride seatsRide = new Ride("601", "Comet Chaser", 3, 95);
        Show seatsShow = new Show("602", "Night Gala", 5, 50);
        park.registerAttraction(seatsRide);
        park.registerAttraction(seatsShow);
        seatsRide.assignOperator(supervisor);
        seatsShow.assignOperator(host);

        Visitor parkVisitorAva = new Visitor("1401", "Ava Patel", 26);
        Visitor parkVisitorLiam = new Visitor("1402", "Liam Wu", 19);
        Visitor parkVisitorSofia = new Visitor("1403", "Sofia Rossi", 41);

        // Ava rides twice and also attends the show: several seats, one person.
        seatsRide.addToWaitingLine(parkVisitorAva);
        seatsRide.addToWaitingLine(parkVisitorLiam);
        seatsRide.addToWaitingLine(parkVisitorAva);
        seatsRide.runCycle();
        seatsShow.addToWaitingLine(parkVisitorAva);
        seatsShow.addToWaitingLine(parkVisitorSofia);
        seatsShow.runCycle();

        park.displaySeatsReport();
        park.countDistinctVisitors();

        // Direct lookup by identifier, including an identifier nobody owns.
        park.findAttraction("602");
        park.findAttraction("999");

        // ==================================================================
        // PART 7 - BACKING UP AND RESTORING THE PARK
        // Everything is written to one text file, one record per line, and read
        // back into a brand new park. Missing and corrupted files are reported.
        // ==================================================================
        System.out.println();
        System.out.println("--- PART 7: BACKING UP AND RESTORING THE PARK ------------------------");

        Park parkToSave = new Park("Sunshine Valley Theme Park");
        Ride savedRide = new Ride("701", "Thunder Coaster", 4, 80);
        Show savedShow = new Show("702", "Starlight Circus", 6, 45);
        parkToSave.registerAttraction(savedRide);
        parkToSave.registerAttraction(savedShow);
        savedRide.assignOperator(supervisor);
        savedShow.assignOperator(host);

        Visitor savedVisitorOne = new Visitor("1501", "Ava Patel", 26, "DAY_PASS", 120);
        Visitor savedVisitorTwo = new Visitor("1502", "Liam Wu", 19, "SEASON_PASS", 310);
        Visitor savedVisitorThree = new Visitor("1503", "Sofia Rossi", 41, "DAY_PASS", 40);

        // Two visitors served by the ride, two still waiting in its line...
        savedRide.addToWaitingLine(savedVisitorOne);
        savedRide.addToWaitingLine(savedVisitorTwo);
        savedRide.runCycle();
        savedRide.addToWaitingLine(savedVisitorThree);
        // ...and one visitor already served by the show.
        savedShow.addToWaitingLine(savedVisitorOne);
        savedShow.runCycle();

        String backupFile = "park-backup.txt";
        ParkFileManager.savePark(parkToSave, backupFile);

        Park restoredPark = ParkFileManager.loadPark(backupFile);
        if (restoredPark != null) {
            System.out.println("Restored park: " + restoredPark);
            restoredPark.displaySeatsReport();
            Attraction restoredRide = restoredPark.findAttraction("701");
            Attraction restoredShow = restoredPark.findAttraction("702");

            // Compare the original and the restored park field by field.
            System.out.println("Ride operator preserved? "
                    + (restoredRide.getOperator() != null
                    && restoredRide.getOperator().getId().equals(savedRide.getOperator().getId())));
            System.out.println("Ride waiting line size: original " + savedRide.getWaitingCount()
                    + ", restored " + restoredRide.getWaitingCount() + " -> match "
                    + (savedRide.getWaitingCount() == restoredRide.getWaitingCount()));
            System.out.println("Ride history size: original " + savedRide.getHistorySize()
                    + ", restored " + restoredRide.getHistorySize() + " -> match "
                    + (savedRide.getHistorySize() == restoredRide.getHistorySize()));
            System.out.println("Ride cycles: original " + savedRide.getCycleCount()
                    + ", restored " + restoredRide.getCycleCount());
            System.out.println("Show history size: original " + savedShow.getHistorySize()
                    + ", restored " + restoredShow.getHistorySize() + " -> match "
                    + (savedShow.getHistorySize() == restoredShow.getHistorySize()));
            restoredRide.displayWaitingLine();
            restoredRide.displayVisitHistory();

            // The restored park is a working park, not just data: it can run.
            restoredRide.runCycle();
            System.out.println("Restored ride ran a cycle; history is now "
                    + restoredRide.getHistorySize() + " visit(s)");

            System.out.println("Visitors are the same objects after restore? "
                    + (restoredRide.getVisitHistory().get(0).equals(savedVisitorOne))
                    + " (equality by id, compared with the original visitor)");
        }

        // Failure 1: the file is not there at all.
        ParkFileManager.loadPark("backup-that-does-not-exist.txt");

        // Failure 2: the file exists but one of its lines is malformed. The bad
        // line is reported and skipped; everything else still loads.
        String corruptedFile = "park-corrupted.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(corruptedFile))) {
            writer.write("PARK|Damaged Park");
            writer.newLine();
            writer.write("STAFF|201|Mia Chen|34|Ride Supervisor|6");
            writer.newLine();
            writer.write("VISITOR|1601|Grace Lee|31|DAY_PASS|10");
            writer.newLine();
            writer.write("RIDE|801|Broken Record Ride");
            writer.newLine();
            writer.write("VISITOR|1602|Omar Haddad|not-a-number|DAY_PASS|10");
            writer.newLine();
            writer.write("SHOW|802|Half Time Show|4|20|201|0");
            writer.newLine();
            writer.write("HISTORY|802|1601");
            writer.newLine();
        } catch (IOException e) {
            System.out.println("[BACKUP] Could not write the test file: " + e.getMessage());
        }
        Park damagedPark = ParkFileManager.loadPark(corruptedFile);
        if (damagedPark != null) {
            System.out.println("Damaged file still produced: " + damagedPark);
            damagedPark.displaySeatsReport();
        }

        // ==================================================================
        // PART 8 - RUNNING THE PARK
        // Attractions run at the same time on a pool of worker threads, and the
        // park-wide total is an AtomicInteger so no update can be lost.
        // ==================================================================
        System.out.println();
        System.out.println("--- PART 8: RUNNING THE PARK CONCURRENTLY ----------------------------");

        Park busyPark = new Park("Sunshine Valley Theme Park");
        Ride concurrentRide = new Ride("803", "Comet Chaser", 3, 110);
        Show concurrentShow = new Show("804", "Laser Orchestra", 4, 40);
        busyPark.registerAttraction(concurrentRide);
        busyPark.registerAttraction(concurrentShow);
        concurrentRide.assignOperator(supervisor);
        concurrentShow.assignOperator(host);

        for (int i = 0; i < 6; i++) {
            concurrentRide.addToWaitingLine(new Visitor(String.valueOf(1701 + i),
                    "Ride Guest " + (i + 1), 20 + i));
        }
        for (int i = 0; i < 5; i++) {
            concurrentShow.addToWaitingLine(new Visitor(String.valueOf(1801 + i),
                    "Show Guest " + (i + 1), 25 + i));
        }

        System.out.println("Ride seats before running: " + concurrentRide.getHistorySize()
                + ", show seats before running: " + concurrentShow.getHistorySize());

        // Instead of one Thread per attraction, a fixed pool of workers takes
        // both jobs. Each job keeps running cycles until its line is empty; the
        // show also performs to an empty house once, to prove a show always runs.
        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<Future<?>> futures = new ArrayList<>();

        futures.add(pool.submit(new Runnable() {
            @Override
            public void run() {
                while (concurrentRide.getWaitingCount() > 0) {
                    concurrentRide.runCycle();
                    // A short pause makes the two attractions visibly take turns
                    // on the console; the work itself is genuinely parallel.
                    pause(120);
                }
                System.out.println("[THREAD] " + Thread.currentThread().getName()
                        + " finished the ride after " + concurrentRide.getCycleCount() + " cycle(s)");
            }
        }));

        futures.add(pool.submit(new Runnable() {
            @Override
            public void run() {
                while (concurrentShow.getWaitingCount() > 0) {
                    concurrentShow.runCycle();
                    pause(120);
                }
                // One extra performance with nobody waiting.
                pause(120);
                concurrentShow.runCycle();
                System.out.println("[THREAD] " + Thread.currentThread().getName()
                        + " finished the show after " + concurrentShow.getCycleCount() + " cycle(s)");
            }
        }));

        pool.shutdown();
        try {
            // Wait for every job to finish before reporting the total.
            boolean finished = pool.awaitTermination(30, TimeUnit.SECONDS);
            System.out.println("All worker threads finished within the timeout? " + finished);
        } catch (InterruptedException e) {
            System.out.println("Interrupted while waiting for the attractions: " + e.getMessage());
            Thread.currentThread().interrupt();
        }

        boolean allJobsDone = true;
        for (Future<?> future : futures) {
            allJobsDone = allJobsDone && future.isDone();
        }
        System.out.println("Every submitted job completed? " + allJobsDone);
        System.out.println("Ride cycles: " + concurrentRide.getCycleCount()
                + ", ride seats: " + concurrentRide.getHistorySize());
        System.out.println("Show cycles: " + concurrentShow.getCycleCount()
                + ", show seats: " + concurrentShow.getHistorySize());
        System.out.println("Park-wide total served (updated by both attractions): "
                + busyPark.getTotalServedParkWide());
        System.out.println("Check: ride seats + show seats = "
                + (concurrentRide.getHistorySize() + concurrentShow.getHistorySize()));

        System.out.println();
        System.out.println("======================================================================");
        System.out.println(" End of simulation");
        System.out.println("======================================================================");
    }

    /**
     * Pauses the calling thread for a moment. Used only by the concurrency
     * demonstration so that the two attractions visibly take turns on the
     * console instead of one finishing before the other prints anything.
     *
     * @param milliseconds how long to pause
     */
    private static void pause(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            System.out.println("A worker thread was interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}