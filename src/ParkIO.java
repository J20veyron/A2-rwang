import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Handles saving and restoring ThemePark state to and from a tagged text file.
 * Keeps all java.io details separated from domain model classes.
 *
 * File format (dependency-ordered, one record per line, comma-separated):
 *   PARK,parkName
 *   STAFF,id,name,age,jobTitle,safetyCertified
 *   VISITOR,id,name,age,ticketType,heightCm
 *   RIDE,id,name,maxCapacity,operatorId,cyclesRun,minHeightCm,closedForInspection,inspectionReport,waitingIds,historyIds
 *   SHOW,id,name,maxCapacity,operatorId,cyclesRun,showTheme,durationMinutes,waitingIds,historyIds
 * Visitor ID lists inside waitingIds and historyIds use ';' as a secondary delimiter.
 */
public class ParkIO {

    /**
     * Checks whether a given File exists, is a regular file, and can be read.
     * Prints clear diagnostic details explaining any failure.
     *
     * @param file target File handle to inspect
     * @return true if the file exists and is readable
     */
    public static boolean isFileReadable(File file) {
        if (file == null) {
            System.out.println("[ParkIO] File check failed: File reference is null.");
            return false;
        }
        if (!file.exists()) {
            System.out.println("[ParkIO] File does not exist: " + file.getAbsolutePath());
            return false;
        }
        if (file.isDirectory()) {
            System.out.println("[ParkIO] Path is a directory, not a file: " + file.getAbsolutePath());
            return false;
        }
        if (!file.canRead()) {
            System.out.println("[ParkIO] File exists but cannot be read (check permissions): " + file.getAbsolutePath());
            return false;
        }
        return true;
    }

    /**
     * Saves the complete state of a ThemePark (park metadata, unique staff operators,
     * unique visitors, rides, and shows with their waiting lines and visit histories)
     * to the given File using BufferedWriter in a try-with-resources block.
     *
     * @param park the ThemePark to persist
     * @param file destination file
     * @return true if backup succeeded, false if an I/O error occurred
     */
    public static boolean savePark(ThemePark park, File file) {
        Objects.requireNonNull(park, "ThemePark to save cannot be null.");
        Objects.requireNonNull(file, "Destination File cannot be null.");

        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        // Collect unique Staff and Visitor entities once so attractions reference them by ID
        Map<Integer, Staff> uniqueStaff = new HashMap<Integer, Staff>();
        Map<Integer, Visitor> uniqueVisitors = new HashMap<Integer, Visitor>();
        List<Attraction> allAttractions = park.getAllAttractions();

        for (int i = 0; i < allAttractions.size(); i++) {
            Attraction attr = allAttractions.get(i);
            if (attr.getOperator() != null) {
                uniqueStaff.put(attr.getOperator().getId(), attr.getOperator());
            }
            collectVisitorsIntoMap(attr.getWaitingLineSnapshot(), uniqueVisitors);
            collectVisitorsIntoMap(attr.getVisitHistorySnapshot(), uniqueVisitors);
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            // 1. Park line
            writer.write("PARK," + cleanText(park.getParkName()));
            writer.newLine();

            // 2. Staff lines (must precede attractions that reference operatorId)
            Iterator<Integer> staffIter = uniqueStaff.keySet().iterator();
            while (staffIter.hasNext()) {
                Staff s = uniqueStaff.get(staffIter.next());
                writer.write("STAFF," + s.getId() + "," + cleanText(s.getName()) + ","
                        + s.getAge() + "," + cleanText(s.getJobTitle()) + "," + s.isSafetyCertified());
                writer.newLine();
            }

            // 3. Visitor lines (must precede attractions that reference visitor IDs)
            Iterator<Integer> visitorIter = uniqueVisitors.keySet().iterator();
            while (visitorIter.hasNext()) {
                Visitor v = uniqueVisitors.get(visitorIter.next());
                writer.write("VISITOR," + v.getId() + "," + cleanText(v.getName()) + ","
                        + v.getAge() + "," + cleanText(v.getTicketType()) + "," + v.getHeightCm());
                writer.newLine();
            }

            // 4. Attraction lines (Ride and Show)
            for (int i = 0; i < allAttractions.size(); i++) {
                Attraction attr = allAttractions.get(i);
                int opId = (attr.getOperator() == null) ? -1 : attr.getOperator().getId();
                String waitingIds = joinVisitorIds(attr.getWaitingLineSnapshot());
                String historyIds = joinVisitorIds(attr.getVisitHistorySnapshot());

                if (attr instanceof Ride) {
                    Ride r = (Ride) attr;
                    writer.write("RIDE," + r.getId() + "," + cleanText(r.getName()) + ","
                            + r.getMaxCapacity() + "," + opId + "," + r.getCyclesRun() + ","
                            + r.getMinHeightCm() + "," + r.isClosedForInspection() + ","
                            + cleanText(r.getInspectionStatus()) + "," + waitingIds + "," + historyIds);
                    writer.newLine();
                } else if (attr instanceof Show) {
                    Show sh = (Show) attr;
                    writer.write("SHOW," + sh.getId() + "," + cleanText(sh.getName()) + ","
                            + sh.getMaxCapacity() + "," + opId + "," + sh.getCyclesRun() + ","
                            + cleanText(sh.getShowTheme()) + "," + sh.getDurationMinutes() + ","
                            + waitingIds + "," + historyIds);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("[ParkIO] ERROR saving park to '" + file.getAbsolutePath()
                    + "': " + e.getMessage());
            return false;
        }

        System.out.println("[ParkIO] Successfully saved '" + park.getParkName() + "' to '"
                + file.getAbsolutePath() + "' (" + uniqueStaff.size() + " staff, "
                + uniqueVisitors.size() + " visitors, " + allAttractions.size()
                + " attractions, size=" + file.length() + " bytes).");
        return true;
    }

    /**
     * Restores a ThemePark from a backup file using BufferedReader inside try-with-resources.
     * Handles missing/unreadable files gracefully without crashing, and skips malformed lines
     * with detailed warnings so remaining valid records are still restored.
     *
     * @param file source backup file
     * @return restored ThemePark instance, or null if the file could not be opened/read
     */
    public static ThemePark loadPark(File file) {
        if (!isFileReadable(file)) {
            System.out.println("[ParkIO] Restore aborted gracefully due to inaccessible file.");
            return null;
        }

        ThemePark restoredPark = null;
        Map<Integer, Staff> staffMap = new HashMap<Integer, Staff>();
        Map<Integer, Visitor> visitorMap = new HashMap<Integer, Visitor>();
        int loadedAttractions = 0;
        int skippedLines = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty() || line.trim().startsWith("#")) {
                    continue;
                }

                try {
                    // Use split(",", -1) so empty trailing waiting/history ID fields are preserved
                    String[] fields = line.split(",", -1);
                    String tag = fields[0].trim();

                    if ("PARK".equals(tag)) {
                        if (fields.length != 2) {
                            throw new IllegalArgumentException("PARK line expects 2 fields, found " + fields.length);
                        }
                        restoredPark = new ThemePark(fields[1].trim());
                    } else if ("STAFF".equals(tag)) {
                        if (fields.length != 6) {
                            throw new IllegalArgumentException("STAFF line expects 6 fields, found " + fields.length);
                        }
                        int id = Integer.parseInt(fields[1].trim());
                        String name = fields[2].trim();
                        int age = Integer.parseInt(fields[3].trim());
                        String jobTitle = fields[4].trim();
                        boolean certified = Boolean.parseBoolean(fields[5].trim());
                        staffMap.put(id, new Staff(id, name, age, jobTitle, certified));
                    } else if ("VISITOR".equals(tag)) {
                        if (fields.length != 6) {
                            throw new IllegalArgumentException("VISITOR line expects 6 fields, found " + fields.length);
                        }
                        int id = Integer.parseInt(fields[1].trim());
                        String name = fields[2].trim();
                        int age = Integer.parseInt(fields[3].trim());
                        String ticket = fields[4].trim();
                        int heightCm = Integer.parseInt(fields[5].trim());
                        visitorMap.put(id, new Visitor(id, name, age, ticket, heightCm));
                    } else if ("RIDE".equals(tag)) {
                        if (fields.length != 11) {
                            throw new IllegalArgumentException("RIDE line expects 11 fields, found " + fields.length);
                        }
                        if (restoredPark == null) {
                            restoredPark = new ThemePark("Restored Theme Park");
                        }
                        int id = Integer.parseInt(fields[1].trim());
                        String name = fields[2].trim();
                        int maxCap = Integer.parseInt(fields[3].trim());
                        int opId = Integer.parseInt(fields[4].trim());
                        int cyclesRun = Integer.parseInt(fields[5].trim());
                        int minHeight = Integer.parseInt(fields[6].trim());
                        boolean closed = Boolean.parseBoolean(fields[7].trim());
                        String report = fields[8].trim();

                        Staff op = resolveStaff(opId, staffMap, lineNumber);
                        Ride ride = new Ride(id, name, maxCap, op, minHeight);
                        List<Visitor> waiting = resolveVisitorList(fields[9], visitorMap, lineNumber, "waiting line");
                        List<Visitor> history = resolveVisitorList(fields[10], visitorMap, lineNumber, "visit history");
                        ride.restoreSnapshot(cyclesRun, waiting, history);
                        ride.restoreInspectionState(closed, report);
                        if (restoredPark.registerAttraction(ride)) {
                            loadedAttractions++;
                        }
                    } else if ("SHOW".equals(tag)) {
                        if (fields.length != 10) {
                            throw new IllegalArgumentException("SHOW line expects 10 fields, found " + fields.length);
                        }
                        if (restoredPark == null) {
                            restoredPark = new ThemePark("Restored Theme Park");
                        }
                        int id = Integer.parseInt(fields[1].trim());
                        String name = fields[2].trim();
                        int maxCap = Integer.parseInt(fields[3].trim());
                        int opId = Integer.parseInt(fields[4].trim());
                        int cyclesRun = Integer.parseInt(fields[5].trim());
                        String theme = fields[6].trim();
                        int duration = Integer.parseInt(fields[7].trim());

                        Staff op = resolveStaff(opId, staffMap, lineNumber);
                        Show show = new Show(id, name, maxCap, op, theme, duration);
                        List<Visitor> waiting = resolveVisitorList(fields[8], visitorMap, lineNumber, "waiting line");
                        List<Visitor> history = resolveVisitorList(fields[9], visitorMap, lineNumber, "visit history");
                        show.restoreSnapshot(cyclesRun, waiting, history);
                        if (restoredPark.registerAttraction(show)) {
                            loadedAttractions++;
                        }
                    } else {
                        throw new IllegalArgumentException("Unknown record tag '" + tag + "'");
                    }
                } catch (RuntimeException e) {
                    skippedLines++;
                    System.out.println("[ParkIO] WARNING - Skipped malformed line " + lineNumber
                            + " (" + e.getMessage() + ") | Content: " + line);
                }
            }

            if (restoredPark == null) {
                restoredPark = new ThemePark("Restored Theme Park (Empty)");
            }
            System.out.println("[ParkIO] Restore summary for '" + file.getName() + "': Park='"
                    + restoredPark.getParkName() + "', Staff=" + staffMap.size()
                    + ", Visitors=" + visitorMap.size() + ", Attractions=" + loadedAttractions
                    + ", Malformed lines skipped=" + skippedLines + ".");
            return restoredPark;
        } catch (IOException e) {
            System.out.println("[ParkIO] ERROR reading backup file '" + file.getAbsolutePath()
                    + "': " + e.getMessage());
            return null;
        }
    }

    /** Inserts all visitors from a snapshot list into a map keyed by visitor ID. */
    private static void collectVisitorsIntoMap(List<Visitor> list, Map<Integer, Visitor> map) {
        for (int i = 0; i < list.size(); i++) {
            Visitor v = list.get(i);
            map.put(v.getId(), v);
        }
    }

    /** Serialises a list of Visitor objects as semicolon-delimited IDs. */
    private static String joinVisitorIds(List<Visitor> list) {
        if (list.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) {
                sb.append(";");
            }
            sb.append(list.get(i).getId());
        }
        return sb.toString();
    }

    /** Resolves an operator ID from the loaded Staff map, logging if missing. */
    private static Staff resolveStaff(int opId, Map<Integer, Staff> staffMap, int lineNumber) {
        if (opId == -1) {
            return null;
        }
        Staff found = staffMap.get(opId);
        if (found == null) {
            System.out.println("[ParkIO] WARNING - Line " + lineNumber
                    + ": Staff operator ID " + opId + " was not found; attraction loaded without operator.");
        }
        return found;
    }

    /** Resolves a semicolon-separated string of visitor IDs into Visitor references. */
    private static List<Visitor> resolveVisitorList(String idListField, Map<Integer, Visitor> visitorMap,
                                                    int lineNumber, String listKind) {
        List<Visitor> result = new ArrayList<Visitor>();
        if (idListField == null || idListField.trim().isEmpty()) {
            return result;
        }
        String[] parts = idListField.trim().split(";");
        for (int i = 0; i < parts.length; i++) {
            String token = parts[i].trim();
            if (token.isEmpty()) {
                continue;
            }
            int vId = Integer.parseInt(token);
            Visitor v = visitorMap.get(vId);
            if (v == null) {
                System.out.println("[ParkIO] WARNING - Line " + lineNumber + ": Visitor ID " + vId
                        + " in " + listKind + " not found (skipped missing visitor reference).");
            } else {
                result.add(v);
            }
        }
        return result;
    }

    /** Strips CSV delimiters from free-form text fields before writing. */
    private static String cleanText(String text) {
        if (text == null) {
            return "";
        }
        return text.replace(",", " ").replace(";", " ").trim();
    }
}
