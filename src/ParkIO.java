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
 * Saves and restores ThemePark state to/from a tagged UTF-8 CSV file.
 * Record order: PARK -> STAFF -> VISITOR -> RIDE/SHOW (using ';' for ID lists).
 */
public class ParkIO {

    /** Checks whether a File exists, is a regular file, and is readable. */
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

    /** Saves complete ThemePark state to CSV using BufferedWriter in try-with-resources. */
    public static boolean savePark(ThemePark park, File file) {
        Objects.requireNonNull(park, "ThemePark to save cannot be null.");
        Objects.requireNonNull(file, "Destination File cannot be null.");
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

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
            writer.write("PARK," + cleanText(park.getParkName()));
            writer.newLine();

            Iterator<Integer> staffIter = uniqueStaff.keySet().iterator();
            while (staffIter.hasNext()) {
                Staff s = uniqueStaff.get(staffIter.next());
                writer.write("STAFF," + s.getId() + "," + cleanText(s.getName()) + ","
                        + s.getAge() + "," + cleanText(s.getJobTitle()) + "," + s.isSafetyCertified());
                writer.newLine();
            }

            Iterator<Integer> visitorIter = uniqueVisitors.keySet().iterator();
            while (visitorIter.hasNext()) {
                Visitor v = uniqueVisitors.get(visitorIter.next());
                writer.write("VISITOR," + v.getId() + "," + cleanText(v.getName()) + ","
                        + v.getAge() + "," + cleanText(v.getTicketType()) + "," + v.getHeightCm());
                writer.newLine();
            }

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
            System.out.println("[ParkIO] ERROR saving park to '" + file.getAbsolutePath() + "': " + e.getMessage());
            return false;
        }

        System.out.println("[ParkIO] Successfully saved '" + park.getParkName() + "' to '"
                + file.getAbsolutePath() + "' (" + uniqueStaff.size() + " staff, "
                + uniqueVisitors.size() + " visitors, " + allAttractions.size()
                + " attractions, size=" + file.length() + " bytes).");
        return true;
    }

    /** Restores a ThemePark from CSV, skipping malformed lines without aborting valid data. */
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
                    String[] fields = line.split(",", -1); // keep trailing empty fields
                    String tag = fields[0].trim();
                    if ("PARK".equals(tag)) {
                        requireFieldCount(fields, 2, tag);
                        restoredPark = new ThemePark(fields[1].trim());
                    } else if ("STAFF".equals(tag)) {
                        requireFieldCount(fields, 6, tag);
                        int id = Integer.parseInt(fields[1].trim());
                        staffMap.put(id, new Staff(id, fields[2].trim(), Integer.parseInt(fields[3].trim()),
                                fields[4].trim(), parseStrictBoolean(fields[5], "safetyCertified")));
                    } else if ("VISITOR".equals(tag)) {
                        requireFieldCount(fields, 6, tag);
                        int id = Integer.parseInt(fields[1].trim());
                        visitorMap.put(id, new Visitor(id, fields[2].trim(), Integer.parseInt(fields[3].trim()),
                                fields[4].trim(), Integer.parseInt(fields[5].trim())));
                    } else if ("RIDE".equals(tag)) {
                        requireFieldCount(fields, 11, tag);
                        if (restoredPark == null) {
                            restoredPark = new ThemePark("Restored Theme Park");
                        }
                        Ride ride = new Ride(Integer.parseInt(fields[1].trim()), fields[2].trim(),
                                Integer.parseInt(fields[3].trim()),
                                resolveStaff(Integer.parseInt(fields[4].trim()), staffMap, lineNumber),
                                Integer.parseInt(fields[6].trim()));
                        ride.restoreSnapshot(Integer.parseInt(fields[5].trim()),
                                resolveVisitorList(fields[9], visitorMap, lineNumber, "waiting line"),
                                resolveVisitorList(fields[10], visitorMap, lineNumber, "visit history"));
                        ride.restoreInspectionState(parseStrictBoolean(fields[7], "closedForInspection"), fields[8].trim());
                        if (restoredPark.registerAttraction(ride)) {
                            loadedAttractions++;
                        }
                    } else if ("SHOW".equals(tag)) {
                        requireFieldCount(fields, 10, tag);
                        if (restoredPark == null) {
                            restoredPark = new ThemePark("Restored Theme Park");
                        }
                        Show show = new Show(Integer.parseInt(fields[1].trim()), fields[2].trim(),
                                Integer.parseInt(fields[3].trim()),
                                resolveStaff(Integer.parseInt(fields[4].trim()), staffMap, lineNumber),
                                fields[6].trim(), Integer.parseInt(fields[7].trim()));
                        show.restoreSnapshot(Integer.parseInt(fields[5].trim()),
                                resolveVisitorList(fields[8], visitorMap, lineNumber, "waiting line"),
                                resolveVisitorList(fields[9], visitorMap, lineNumber, "visit history"));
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
            System.out.println("[ParkIO] ERROR reading backup file '" + file.getAbsolutePath() + "': " + e.getMessage());
            return null;
        }
    }

    private static void requireFieldCount(String[] fields, int expected, String tag) {
        if (fields.length != expected) {
            throw new IllegalArgumentException(tag + " line expects " + expected + " fields, found " + fields.length);
        }
    }

    private static boolean parseStrictBoolean(String raw, String fieldLabel) {
        String trimmed = raw.trim();
        if ("true".equalsIgnoreCase(trimmed)) {
            return true;
        }
        if ("false".equalsIgnoreCase(trimmed)) {
            return false;
        }
        throw new IllegalArgumentException(fieldLabel + " expects true/false, got: " + trimmed);
    }

    private static void collectVisitorsIntoMap(List<Visitor> list, Map<Integer, Visitor> map) {
        for (int i = 0; i < list.size(); i++) {
            map.put(list.get(i).getId(), list.get(i));
        }
    }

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

    private static String cleanText(String text) {
        return (text == null) ? "" : text.replace(",", " ").replace(";", " ").trim();
    }
}
