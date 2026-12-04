import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Main driver class for PROG2004 Assessment 2 - Theme Park Attraction and Visitor Management System.
 * Prompts for mode selection (automated Parts 1-8 demo or interactive preset-CSV console), or accepts
 * direct --demo / --interactive command-line arguments.
 */
public class AssignmentTwo {

    public static void main(String[] args) {
        File defaultData = resolveDataFile("preset_park.csv");
        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            runFullDemonstration();
            return;
        }
        if (args.length > 0 && "--interactive".equalsIgnoreCase(args[0])) {
            ParkConsole.run((args.length > 1) ? new File(args[1]) : defaultData);
            return;
        }

        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        System.out.println("==========================================================================");
        System.out.println("  PROG2004 Assessment 2 - Theme Park Attraction & Visitor Management System ");
        System.out.println("==========================================================================");

        boolean hasExecuted = false;
        while (true) {
            System.out.println("\nSelect launch mode:");
            System.out.println("  1. Run full automated demonstration (Parts 1-8) [Default - press Enter]");
            System.out.println("  2. Launch interactive Theme Park console (preset CSV + add/save)");
            System.out.println("  3. Exit");
            System.out.print("Enter mode (1-3): ");
            if (!scanner.hasNextLine()) {
                if (!hasExecuted) {
                    runFullDemonstration();
                }
                return;
            }
            String mode = scanner.nextLine().trim();
            if (mode.isEmpty() || "1".equals(mode)) {
                runFullDemonstration();
                hasExecuted = true;
            } else if ("2".equals(mode)) {
                ParkConsole.run(defaultData, scanner);
                hasExecuted = true;
            } else if ("3".equals(mode)) {
                System.out.println("Exiting Theme Park Management System.");
                return;
            } else {
                System.out.println("Invalid selection. Please enter 1, 2, or 3.");
            }
        }
    }

    private static void runFullDemonstration() {
        System.out.println("\n==========================================================================");
        System.out.println("  PROG2004 Assessment 2 - Theme Park Attraction & Visitor Management System ");
        System.out.println("==========================================================================");
        demonstratePart1People();
        demonstratePart2AttractionsAndInspection();
        demonstratePart3WaitingLine();
        demonstratePart4VisitHistory();
        demonstratePart5OperatingAttractions();
        demonstratePart6ManagingPark();
        demonstratePart7BackupAndRestore();
        demonstratePart8ConcurrentOperations();
        System.out.println("\n==========================================================================");
        System.out.println("                 End of Assessment 2 Complete Demonstration               ");
        System.out.println("==========================================================================");
    }

    // PART 1: Modelling the Park's People
    private static void demonstratePart1People() {
        printSectionHeader("PART 1: MODELLING THE PARK'S PEOPLE");
        Staff staff1 = new Staff(1001, "Liam Carter", 29, "Senior Ride Operator", true);
        Staff staff2 = new Staff(1002, "Maya Lin", 24, "Stage Manager");
        Visitor v1 = new Visitor(2001, "Alice Green", 28, "VIP", 168);
        Visitor v2 = new Visitor(2002, "Noah Brown", 12, "Child", 115);
        Visitor v3 = new Visitor(2003, "Sophia Wang", 35); // defaults to Standard, 165cm
        Visitor v4 = new Visitor(2004, "Lucas Patel", 19, "Express", 176);

        System.out.println("--- Created Staff & Visitor Objects ---");
        System.out.println("  " + staff1);
        System.out.println("  " + staff2);
        System.out.println("  " + v1);
        System.out.println("  " + v2);
        System.out.println("  " + v3);
        System.out.println("  " + v4);

        System.out.println("\n--- Testing Controlled Encapsulation (Rejecting Invalid State) ---");
        try {
            new Visitor(-5, "Invalid Guest", 20);
        } catch (IllegalArgumentException e) {
            System.out.println("[Validation Guard] Rejected invalid visitor creation: " + e.getMessage());
        }
        try {
            v3.setAge(150);
        } catch (IllegalArgumentException e) {
            System.out.println("[Validation Guard] Rejected invalid age update: " + e.getMessage());
        }
        try {
            v3.setHeightCm(30);
        } catch (IllegalArgumentException e) {
            System.out.println("[Validation Guard] Rejected invalid height update: " + e.getMessage());
        }

        Visitor duplicateAlice = new Visitor(2001, "Alice G.", 28, "VIP");
        System.out.println("\n--- Verifying Visitor Identity via equals() ---");
        System.out.println("  v1.equals(duplicateAlice) [same ID 2001]: " + v1.equals(duplicateAlice));
        System.out.println("  v1.equals(v2) [ID 2001 vs 2002]:        " + v1.equals(v2));

        List<Visitor> visitors = new ArrayList<Visitor>();
        visitors.add(v1);
        visitors.add(v2);
        visitors.add(v3);
        visitors.add(v4);
        System.out.println("\n--- Visitors Before Ordering by Age ---");
        printVisitorItems(visitors);
        Collections.sort(visitors);
        System.out.println("\n--- Visitors After Collections.sort() (Ordered by Age Ascending) ---");
        printVisitorItems(visitors);
    }

    // PART 2: Modelling the Park's Attractions and Safety Inspection
    private static void demonstratePart2AttractionsAndInspection() {
        printSectionHeader("PART 2: MODELLING ATTRACTIONS, TOILETS & INSPECTIONS");
        Staff inspector = new Staff(1010, "Rachel Stone", 34, "Safety Inspector", true);
        Staff stageOp = new Staff(1011, "Daniel Cho", 27, "Show Host", false);
        Ride coaster = new Ride(1, "Thunder Vortex", 4, null, 130);
        Show stuntShow = new Show(2, "Pirate Lagoon Live", 10, null, "Action Stunt Show", 40);
        Toilet northToilet = new Toilet("WC-01", "North Plaza", 8);
        Visitor guest = new Visitor(2010, "Emma Davis", 22, "Standard");

        System.out.println("--- Initial Attraction & Facility State ---");
        System.out.println("  " + coaster);
        System.out.println("  " + stuntShow);
        System.out.println("  " + northToilet);

        System.out.println("\n--- Assigning and Removing Staff Operators ---");
        coaster.assignOperator(inspector);
        stuntShow.assignOperator(stageOp);
        coaster.removeOperator();
        coaster.assignOperator(inspector);

        System.out.println("\n--- Uncertified Staff Refused From Performing Inspection ---");
        stageOp.startInspection(coaster);

        System.out.println("\n--- Inspecting a Ride (Closed During Inspection, Then Reopened) ---");
        inspector.startInspection(coaster);
        System.out.println("  During inspection -> isClosedForInspection(): " + coaster.isClosedForInspection()
                + " | " + coaster.getInspectionStatus());
        inspector.finishInspection(coaster, true, "Brakes and harnesses verified OK");
        System.out.println("  After passing inspection -> isClosedForInspection(): " + coaster.isClosedForInspection());

        System.out.println("\n--- Inspecting a Toilet (Closed During Inspection -> Visitor Entry Denied) ---");
        inspector.startInspection(northToilet);
        northToilet.useFacility(guest);
        inspector.finishInspection(northToilet, true, "Cleaned and restocked");
        northToilet.useFacility(guest);
    }

    // PART 3: The Waiting Line (FIFO Queue via ArrayDeque)
    private static void demonstratePart3WaitingLine() {
        printSectionHeader("PART 3: THE WAITING LINE (FIFO QUEUE)");
        Ride ferrisWheel = new Ride(3, "Skyline Ferris Wheel", 4); // default minHeightCm = 120cm
        ferrisWheel.joinWaitingLine(new Visitor(2101, "Oliver Kim", 21, "Standard", 172));
        ferrisWheel.joinWaitingLine(new Visitor(2105, "Timmy Park", 7, "Child", 110)); // below 120cm -> refused
        ferrisWheel.joinWaitingLine(new Visitor(2102, "Mia Wilson", 16, "Child", 120)); // exact 120cm -> accepted
        ferrisWheel.joinWaitingLine(new Visitor(2103, "Ethan Brooks", 30, "VIP", 180));
        ferrisWheel.joinWaitingLine(new Visitor(2104, "Chloe Zhang", 25, "Express", 163));

        System.out.println();
        ferrisWheel.displayWaitingLine();
        System.out.println("\n--- Serving Next Visitor From Front of Line ---");
        ferrisWheel.serveNextVisitor();
        System.out.println();
        ferrisWheel.displayWaitingLine();

        System.out.println("\n--- Draining Line & Verifying Empty-Queue Feedback ---");
        ferrisWheel.serveNextVisitor();
        ferrisWheel.serveNextVisitor();
        ferrisWheel.serveNextVisitor();
        ferrisWheel.serveNextVisitor(); // gracefully reports empty queue
    }

    // PART 4: The Visit History (LinkedList + Iterator + Two Orderings)
    private static void demonstratePart4VisitHistory() {
        printSectionHeader("PART 4: THE VISIT HISTORY");
        Show magicShow = new Show(4, "Starlight Magic Theatre", 8, "Illusion & Magic");
        Visitor a1 = new Visitor(2201, "Zoe Chen", 27, "VIP");
        Visitor a2 = new Visitor(2202, "Aaron Reed", 41, "Standard");
        Visitor a3 = new Visitor(2203, "Hannah White", 14, "Child");
        Visitor a4 = new Visitor(2204, "Aaron Reed", 19, "Express");
        Visitor absentVisitor = new Visitor(2299, "Ghost Guest", 30);

        magicShow.recordVisitorInHistory(a1);
        magicShow.recordVisitorInHistory(a2);
        magicShow.recordVisitorInHistory(a3);
        magicShow.recordVisitorInHistory(a4);
        magicShow.recordVisitorInHistory(a1); // repeat visit allowed

        System.out.println();
        magicShow.hasServedVisitor(new Visitor(2202, "Aaron Reed", 41, "Standard"));
        magicShow.hasServedVisitor(absentVisitor);
        magicShow.reportVisitHistoryCount();

        System.out.println();
        magicShow.displayVisitHistory();
        System.out.println();
        magicShow.displayVisitHistoryByAge();
        System.out.println();
        magicShow.displayVisitHistoryByNameAndTicket();
    }

    // PART 5: Operating an Attraction (Running Cycles & Refusal Cases)
    private static void demonstratePart5OperatingAttractions() {
        printSectionHeader("PART 5: OPERATING AN ATTRACTION (SINGLE CYCLES)");
        Staff rideOp = new Staff(1020, "Jack Miller", 26, "Ride Controller");
        Staff showOp = new Staff(1021, "Grace Hall", 31, "Show Director");
        Ride rapids = new Ride(5, "Canyon River Rapids", 2, null, 110);
        Show dolphinShow = new Show(6, "Ocean Splash Show", 5, null, "Marine Life", 35);

        System.out.println("--- Error Case 1: Ride with NO Operator Refuses to Run ---");
        rapids.joinWaitingLine(new Visitor(2301, "Noah", 20, "Standard"));
        rapids.joinWaitingLine(new Visitor(2302, "Ella", 22, "VIP"));
        rapids.joinWaitingLine(new Visitor(2303, "Ben", 18, "Standard"));
        rapids.runCycle();

        System.out.println("\n--- Assign Operators and Inspect Before/After Cycle ---");
        rapids.assignOperator(rideOp);
        dolphinShow.assignOperator(showOp);
        System.out.println("\nBefore Cycle 1 -> Queue: " + rapids.getWaitingLineSize()
                + " | History: " + rapids.getVisitHistoryCount() + " | Cycles: " + rapids.getCyclesRun());
        rapids.runCycle();
        System.out.println("After Cycle 1  -> Queue: " + rapids.getWaitingLineSize()
                + " | History: " + rapids.getVisitHistoryCount() + " | Cycles: " + rapids.getCyclesRun());
        rapids.displayWaitingLine();
        rapids.displayVisitHistory();

        System.out.println("\n--- Cycle 2 Serves Last Visitor, Cycle 3 Refuses Empty Ride Queue ---");
        rapids.runCycle();
        rapids.runCycle();

        System.out.println("\n--- Error Case 2: Ride Closed for Inspection Refuses Even with Waiting Visitor ---");
        rapids.joinWaitingLine(new Visitor(2304, "Ruby", 29, "Express"));
        rideOp.startInspection(rapids);
        rapids.runCycle();
        rideOp.finishInspection(rapids, true, "Sensors cleared");
        rapids.runCycle();

        System.out.println("\n--- Show Goes Ahead Even to an Empty House ---");
        System.out.println("Show before empty cycle -> Queue: " + dolphinShow.getWaitingLineSize()
                + " | Cycles: " + dolphinShow.getCyclesRun());
        dolphinShow.runCycle();
        System.out.println("Show after empty cycle  -> Queue: " + dolphinShow.getWaitingLineSize()
                + " | Cycles: " + dolphinShow.getCyclesRun());
    }

    // PART 6: Managing the Park (HashMap Lookup & HashSet Distinct Visitors)
    private static void demonstratePart6ManagingPark() {
        printSectionHeader("PART 6: MANAGING THE PARK");
        ThemePark park = new ThemePark("Wonderland Adventure Park");
        Staff op1 = new Staff(1030, "Sam Brooks", 28, "Coaster Lead");
        Staff op2 = new Staff(1031, "Nina Park", 25, "Show Lead");
        Ride coaster = new Ride(101, "Hyper Coaster", 3, op1, 140);
        Ride carousel = new Ride(102, "Royal Carousel", 4, op1, 0);
        Show fireworks = new Show(103, "Evening Fireworks", 50, op2, "Night Spectacular", 25);

        park.registerAttraction(coaster);
        park.registerAttraction(carousel);
        park.registerAttraction(fireworks);

        Visitor leo = new Visitor(2401, "Leo Chen", 24, "VIP");
        Visitor ava = new Visitor(2402, "Ava Patel", 19, "Standard");
        Visitor max = new Visitor(2403, "Max Taylor", 33, "Express");

        coaster.joinWaitingLine(leo);
        coaster.joinWaitingLine(ava);
        coaster.runCycle();
        coaster.joinWaitingLine(leo);
        coaster.runCycle();
        carousel.joinWaitingLine(leo);
        carousel.joinWaitingLine(max);
        carousel.runCycle();
        fireworks.runCycle();

        System.out.println("\n--- Direct Single-Step Attraction Lookup by ID ---");
        park.getAttractionById(102);
        park.getAttractionById(999);
        System.out.println();
        park.reportSeatsServedPerAttraction();
        System.out.println("\n--- Park-Wide Distinct Visitor Count (Same Visitor Counted Once) ---");
        park.reportDistinctVisitorCount();
    }

    // PART 7: Backing Up and Restoring the Park (ParkIO & Error Recovery)
    private static void demonstratePart7BackupAndRestore() {
        printSectionHeader("PART 7: BACKING UP AND RESTORING THE PARK");
        ThemePark originalPark = new ThemePark("Sunshine Coast Theme Park");
        Staff opRide = new Staff(1040, "Owen Cooper", 32, "Senior Technician", true);
        Staff opShow = new Staff(1041, "Ivy Nguyen", 29, "Theatre Lead", false);
        Ride dropTower = new Ride(201, "Sky Drop Tower", 2, opRide, 135);
        Show waterShow = new Show(202, "Dolphin Cove Live", 3, opShow, "Aquatic Acrobatics", 30);

        Visitor v1 = new Visitor(2501, "Clara Wu", 22, "VIP", 162);
        Visitor v2 = new Visitor(2502, "Henry Adams", 15, "Child", 150);
        Visitor v3 = new Visitor(2503, "Grace Martin", 40, "Standard", 170);
        Visitor v4 = new Visitor(2504, "Dylan Scott", 26, "Express", 178);

        dropTower.joinWaitingLine(v1);
        dropTower.joinWaitingLine(v2);
        dropTower.runCycle();
        dropTower.joinWaitingLine(v3);
        waterShow.joinWaitingLine(v4);
        waterShow.joinWaitingLine(v1);
        waterShow.runCycle();

        originalPark.registerAttraction(dropTower);
        originalPark.registerAttraction(waterShow);

        File backupFile = resolveDataFile("park_backup.csv");
        System.out.println("--- 7a. Saving Original Park to File ---");
        ParkIO.savePark(originalPark, backupFile);

        System.out.println("\n--- 7b. Restoring Park Into Fresh Instance & Verifying Match ---");
        ThemePark restoredPark = ParkIO.loadPark(backupFile);
        if (restoredPark != null) {
            System.out.println("  Original attractions: " + originalPark.getAttractionCount()
                    + " | Restored attractions: " + restoredPark.getAttractionCount());
            System.out.println("  Original distinct visitors: " + originalPark.getDistinctVisitorsServed().size()
                    + " | Restored distinct visitors: " + restoredPark.getDistinctVisitorsServed().size());
            restoredPark.reportSeatsServedPerAttraction();
            Attraction restoredDrop = restoredPark.getAttractionById(201);
            if (restoredDrop != null) {
                System.out.println("  Restored Drop Tower details: " + restoredDrop);
                restoredDrop.displayWaitingLine();
                restoredDrop.displayVisitHistory();
            }
        }

        System.out.println("\n--- 7c. Testing Missing Backup File (Graceful Failure) ---");
        ThemePark missingResult = ParkIO.loadPark(resolveDataFile("does_not_exist.csv"));
        System.out.println("  Missing file load returned: " + missingResult + " (program continues safely!)");

        System.out.println("\n--- 7d. Testing Corrupted Backup File (Skip Bad Lines, Preserve Valid Data) ---");
        File corruptFile = resolveDataFile("corrupt_backup.csv");
        writeDeliberatelyCorruptFile(corruptFile);
        ThemePark recoveredPark = ParkIO.loadPark(corruptFile);
        if (recoveredPark != null) {
            recoveredPark.reportSeatsServedPerAttraction();
        }
    }

    private static void writeDeliberatelyCorruptFile(File file) {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            bw.write("PARK,Recovered Park"); bw.newLine();
            bw.write("STAFF,1050,Victor King,35,Ride Op,true"); bw.newLine();
            bw.write("VISITOR,2601,Sophie Lee,21,VIP,165"); bw.newLine();
            bw.write("VISITOR,bad_id,Broken Visitor,abc,VIP,160"); bw.newLine();
            bw.write("UNKNOWN_TAG,1,2,3"); bw.newLine();
            bw.write("RIDE,301"); bw.newLine();
            bw.write("SHOW,302,Laser Fantasy,10,1050,2,Sci-Fi Light Show,25,,2601;9999"); bw.newLine();
            System.out.println("[Part7 Test] Wrote deliberately corrupted file: " + file.getAbsolutePath());
        } catch (IOException e) {
            System.out.println("[Part7 Test] Failed to write corrupt test file: " + e.getMessage());
        }
    }

    // PART 8: Running the Park Concurrently (Thread Pool + synchronized)
    private static void demonstratePart8ConcurrentOperations() {
        printSectionHeader("PART 8: RUNNING ATTRACTIONS CONCURRENTLY");
        ThemePark concurrentPark = new ThemePark("Metro Funworld");
        Ride rideA = new Ride(401, "Lightning Coaster", 2, new Staff(1061, "Ops Alpha", 30, "Ride Lead"), 130);
        Ride rideB = new Ride(402, "Splash Flume", 3, new Staff(1062, "Ops Beta", 29, "Ride Lead"), 110);
        Show showA = new Show(403, "Acrobat Arena", 3, new Staff(1063, "Ops Gamma", 27, "Stage Lead"), "Acrobatics", 25);
        Show showB = new Show(404, "Parade Finale", 2, new Staff(1064, "Ops Delta", 33, "Stage Lead"), "Evening Parade", 20);

        for (int i = 1; i <= 4; i++) {
            rideA.joinWaitingLine(new Visitor(3100 + i, "RiderA-" + i, 18 + i, "Standard"));
        }
        for (int i = 1; i <= 5; i++) {
            rideB.joinWaitingLine(new Visitor(3200 + i, "RiderB-" + i, 20 + i, "Express"));
        }
        for (int i = 1; i <= 4; i++) {
            showA.joinWaitingLine(new Visitor(3300 + i, "GuestA-" + i, 25 + i, "VIP"));
        }
        for (int i = 1; i <= 2; i++) {
            showB.joinWaitingLine(new Visitor(3400 + i, "GuestB-" + i, 30 + i, "Standard"));
        }

        concurrentPark.registerAttraction(rideA);
        concurrentPark.registerAttraction(rideB);
        concurrentPark.registerAttraction(showA);
        concurrentPark.registerAttraction(showB);

        List<Attraction> schedule = new ArrayList<Attraction>();
        schedule.add(rideA);
        schedule.add(rideB);
        schedule.add(showA);
        schedule.add(showB);

        System.out.println("\n--- Launching 4 Attractions on a Fixed Thread Pool (poolSize = 4, 2 cycles each) ---");
        System.out.println("Expected total visitors served across all 4 attractions: 4 + 5 + 4 + 2 = 15");
        int actualTotal = concurrentPark.runAttractionsConcurrently(schedule, 2, 4);

        System.out.println("\n--- Post-Concurrency Verification ---");
        concurrentPark.reportSeatsServedPerAttraction();
        System.out.println("Final synchronised park-wide concurrent tally = " + actualTotal
                + " (Matches expected 15? " + (actualTotal == 15) + ")");
    }

    private static void printVisitorItems(List<Visitor> visitors) {
        for (int i = 0; i < visitors.size(); i++) {
            System.out.println("  " + visitors.get(i));
        }
    }

    /** Resolves data/ files regardless of whether launched from project root, src/, or workspace root. */
    private static File resolveDataFile(String fileName) {
        String[] baseDirs = {
            "data",
            ".." + File.separator + "data",
            "A2-rwang" + File.separator + "data",
            "A2" + File.separator + "A2-rwang" + File.separator + "data"
        };
        for (int i = 0; i < baseDirs.length; i++) {
            File dir = new File(baseDirs[i]);
            if (dir.isDirectory()) {
                return new File(dir, fileName);
            }
        }
        return new File("data" + File.separator + fileName);
    }

    private static void printSectionHeader(String title) {
        System.out.println("\n==========================================================================");
        System.out.println("  " + title);
        System.out.println("==========================================================================");
    }
}
