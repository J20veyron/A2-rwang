import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

/**
 * Interactive console menu allowing preset CSV loading, live creation of attractions/visitors,
 * safety inspections, cycle execution, and saving changes back to CSV.
 */
public class ParkConsole {

    /** Starts the interactive park management session backed by the given CSV file. */
    public static void run(File dataFile) {
        run(dataFile, new Scanner(System.in, StandardCharsets.UTF_8));
    }

    /** Starts the interactive park management session using an existing console Scanner. */
    public static void run(File dataFile, Scanner scanner) {
        ThemePark park = loadOrCreateDefault(dataFile);
        System.out.println("\n=== Interactive Theme Park Console (" + park.getParkName() + ") ===");
        System.out.println("Data file: " + dataFile.getPath());

        boolean running = true;
        while (running) {
            printMenu();
            if (!scanner.hasNextLine()) {
                break;
            }
            String choice = scanner.nextLine().trim();
            try {
                if ("1".equals(choice)) {
                    showOverview(park);
                } else if ("2".equals(choice)) {
                    addAttractionPrompt(park, scanner);
                } else if ("3".equals(choice)) {
                    addVisitorToQueuePrompt(park, scanner);
                } else if ("4".equals(choice)) {
                    runCyclePrompt(park, scanner);
                } else if ("5".equals(choice)) {
                    inspectRidePrompt(park, scanner);
                } else if ("6".equals(choice)) {
                    ParkIO.savePark(park, dataFile);
                } else if ("7".equals(choice)) {
                    running = false;
                } else {
                    System.out.println("[Console] Invalid choice: '" + choice + "'. Please enter 1-7.");
                }
            } catch (RuntimeException e) {
                System.out.println("[Console ERROR] Invalid input: " + e.getMessage());
            }
        }
        System.out.println("[Console] Exited interactive mode.");
    }

    private static ThemePark loadOrCreateDefault(File dataFile) {
        if (ParkIO.isFileReadable(dataFile)) {
            ThemePark loaded = ParkIO.loadPark(dataFile);
            if (loaded != null) {
                return loaded;
            }
        }
        ThemePark fallback = new ThemePark("Starlight Theme Park");
        Staff rideOp = new Staff(1001, "Liam Carter", 29, "Senior Ride Operator", true);
        Staff showOp = new Staff(1002, "Maya Lin", 24, "Stage Manager", true);
        fallback.registerAttraction(new Ride(101, "Thunder Vortex", 3, rideOp, 130));
        fallback.registerAttraction(new Ride(102, "Splash Rapids", 4, rideOp, 110));
        fallback.registerAttraction(new Show(201, "Pirate Lagoon Live", 10, showOp, "Action Stunt Show", 35));
        return fallback;
    }

    private static void printMenu() {
        System.out.println("\n--- Park Menu ---");
        System.out.println("  1. View park overview & statistics");
        System.out.println("  2. Add new Ride or Show");
        System.out.println("  3. Add new Visitor & join attraction queue");
        System.out.println("  4. Run one cycle on an attraction");
        System.out.println("  5. Perform safety inspection on a Ride");
        System.out.println("  6. Save park state to CSV");
        System.out.println("  7. Exit");
        System.out.print("Select option: ");
    }

    private static void showOverview(ThemePark park) {
        System.out.println("\n--- Park Overview: " + park.getParkName() + " ---");
        List<Attraction> all = park.getAllAttractions();
        for (int i = 0; i < all.size(); i++) {
            System.out.println("  " + all.get(i));
        }
        park.reportSeatsServedPerAttraction();
        System.out.println("[ThemePark] Distinct visitors served: " + park.getDistinctVisitorsServed().size() + ".");
    }

    private static void addAttractionPrompt(ThemePark park, Scanner scanner) {
        String kind = readText(scanner, "Type (ride/show): ").toLowerCase();
        if (!"ride".equals(kind) && !"show".equals(kind)) {
            System.out.println("[Console] Unknown type '" + kind + "'. Expected 'ride' or 'show'.");
            return;
        }
        int id = readInt(scanner, "Attraction ID (positive integer): ");
        if (id <= 0) {
            throw new IllegalArgumentException("Attraction ID must be positive, got: " + id);
        }
        if (park.hasAttraction(id)) {
            System.out.println("[Console] Attraction ID " + id + " already exists.");
            return;
        }
        String name = readText(scanner, "Attraction name: ");
        int cap = readInt(scanner, "Max capacity per cycle: ");
        Staff operator = readOperatorChoice(park, scanner);
        if ("ride".equals(kind)) {
            int minH = readInt(scanner, "Minimum height in cm (>= 0): ");
            park.registerAttraction(new Ride(id, name, cap, operator, minH));
        } else {
            String theme = readText(scanner, "Show theme: ");
            int dur = readInt(scanner, "Duration in minutes: ");
            park.registerAttraction(new Show(id, name, cap, operator, theme, dur));
        }
    }

    private static void addVisitorToQueuePrompt(ThemePark park, Scanner scanner) {
        int attrId = readInt(scanner, "Target Attraction ID: ");
        Attraction attr = park.getAttractionById(attrId);
        if (attr == null) {
            return;
        }
        int id = readInt(scanner, "Visitor ID (positive integer): ");
        if (id <= 0) {
            throw new IllegalArgumentException("Visitor ID must be positive, got: " + id);
        }
        Visitor existing = findVisitorById(park, id);
        if (existing != null) {
            System.out.println("[Console] Reusing existing visitor ID " + id + ": " + existing.getName() + ".");
            attr.joinWaitingLine(existing);
            return;
        }
        String name = readText(scanner, "Visitor name: ");
        int age = readInt(scanner, "Visitor age (1-120): ");
        String ticket = readText(scanner, "Ticket type (e.g. Standard/VIP/Child/Express): ");
        int height = readInt(scanner, "Height in cm (50-250): ");
        attr.joinWaitingLine(new Visitor(id, name, age, ticket, height));
    }

    private static void runCyclePrompt(ThemePark park, Scanner scanner) {
        Attraction attr = park.getAttractionById(readInt(scanner, "Attraction ID to run: "));
        if (attr != null) {
            attr.runCycle();
        }
    }

    private static void inspectRidePrompt(ThemePark park, Scanner scanner) {
        Attraction attr = park.getAttractionById(readInt(scanner, "Ride ID to inspect: "));
        if (attr == null) {
            return;
        }
        if (!(attr instanceof Ride)) {
            System.out.println("[Console] Only Rides implement Inspectable; Shows do not require inspection.");
            return;
        }
        Staff inspector = attr.getOperator();
        if (inspector == null) {
            System.out.println("No operator currently assigned. Enter inspector details:");
            inspector = readStaff(scanner);
        }
        boolean passed = readBoolean(scanner, "Did inspection pass? (true/false or y/n): ");
        String notes = readText(scanner, "Inspection notes: ");
        inspector.performInspection((Ride) attr, passed, notes);
    }

    private static Staff readOperatorChoice(ThemePark park, Scanner scanner) {
        String mode = readText(scanner, "Operator (none/existing/new): ").toLowerCase();
        if ("none".equals(mode)) {
            return null;
        }
        if ("existing".equals(mode)) {
            printAvailableStaff(park);
            int staffId = readInt(scanner, "Existing Staff ID: ");
            Staff existing = findStaffById(park, staffId);
            if (existing == null) {
                throw new IllegalArgumentException("Staff ID " + staffId + " not found in current park.");
            }
            return existing;
        }
        if ("new".equals(mode)) {
            return readStaff(scanner);
        }
        throw new IllegalArgumentException("Expected none, existing, or new; got: " + mode);
    }

    private static void printAvailableStaff(ThemePark park) {
        List<Attraction> all = park.getAllAttractions();
        List<Staff> seen = new java.util.ArrayList<Staff>();
        for (int i = 0; i < all.size(); i++) {
            Staff op = all.get(i).getOperator();
            if (op != null && !containsStaffId(seen, op.getId())) {
                seen.add(op);
            }
        }
        if (seen.isEmpty()) {
            System.out.println("Available staff: (none assigned yet)");
            return;
        }
        StringBuilder sb = new StringBuilder("Available staff: ");
        for (int i = 0; i < seen.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(seen.get(i).getId()).append(" (").append(seen.get(i).getName()).append(")");
        }
        System.out.println(sb.toString());
    }

    private static boolean containsStaffId(List<Staff> staffList, int staffId) {
        for (int i = 0; i < staffList.size(); i++) {
            if (staffList.get(i).getId() == staffId) {
                return true;
            }
        }
        return false;
    }

    private static Staff findStaffById(ThemePark park, int staffId) {
        List<Attraction> all = park.getAllAttractions();
        for (int i = 0; i < all.size(); i++) {
            Staff op = all.get(i).getOperator();
            if (op != null && op.getId() == staffId) {
                return op;
            }
        }
        return null;
    }

    private static Visitor findVisitorById(ThemePark park, int visitorId) {
        List<Attraction> all = park.getAllAttractions();
        for (int i = 0; i < all.size(); i++) {
            Attraction attr = all.get(i);
            Visitor found = findVisitorInList(attr.getWaitingLineSnapshot(), visitorId);
            if (found != null) {
                return found;
            }
            found = findVisitorInList(attr.getVisitHistorySnapshot(), visitorId);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private static Visitor findVisitorInList(List<Visitor> visitors, int visitorId) {
        for (int i = 0; i < visitors.size(); i++) {
            if (visitors.get(i).getId() == visitorId) {
                return visitors.get(i);
            }
        }
        return null;
    }

    private static Staff readStaff(Scanner scanner) {
        int id = readInt(scanner, "Staff ID (positive integer): ");
        String name = readText(scanner, "Staff name: ");
        int age = readInt(scanner, "Staff age (>= 18): ");
        String title = readText(scanner, "Job title: ");
        boolean cert = readBoolean(scanner, "Safety certified? (true/false or y/n): ");
        return new Staff(id, name, age, title, cert);
    }

    private static boolean readBoolean(Scanner scanner, String prompt) {
        String raw = readText(scanner, prompt).toLowerCase();
        if ("true".equals(raw) || "y".equals(raw) || "yes".equals(raw)) {
            return true;
        }
        if ("false".equals(raw) || "n".equals(raw) || "no".equals(raw)) {
            return false;
        }
        throw new IllegalArgumentException("Expected true/false or y/n, got: " + raw);
    }

    private static String readText(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("Unexpected end of console input.");
        }
        return scanner.nextLine().trim();
    }

    private static int readInt(Scanner scanner, String prompt) {
        return Integer.parseInt(readText(scanner, prompt));
    }
}
