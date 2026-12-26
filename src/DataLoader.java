import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Course;
import model.Instructor;
import model.Room;
import model.Session;
import model.SpecialRequest;
import model.TimeSlot;
import java.util.Locale;

public class DataLoader {
    private List<String> warnings;
    private List<Instructor> instructors;
    private List<Room> rooms;
    private List<Course> courses;
    private List<SpecialRequest> requests;
    private Map<String, Instructor> instructorMap;
    private Map<String, Room> roomMap;
    private Map<String, Course> courseMap;
    private boolean dataLoaded;

    public DataLoader() {
        this.warnings = new ArrayList<>();
        this.instructors = new ArrayList<>();
        this.rooms = new ArrayList<>();
        this.courses = new ArrayList<>();
        this.requests = new ArrayList<>();
        this.instructorMap = new HashMap<>();
        this.roomMap = new HashMap<>();
        this.courseMap = new HashMap<>();
        this.dataLoaded = false;
    }

    public void loadInputData() {
        String baseDir = resolveDataDir();
        loadInputData(
                baseDir + File.separator + "instructors.txt",
                baseDir + File.separator + "rooms.csv",
                baseDir + File.separator + "courses.csv",
                baseDir + File.separator + "constraints.txt"
        );
    }

    public void loadInputData(String instructorsPath, String roomsPath,
                              String coursesPath, String constraintsPath) {
        warnings.clear();
        instructors.clear();
        rooms.clear();
        courses.clear();
        requests.clear();
        instructorMap.clear();
        roomMap.clear();
        courseMap.clear();

        // Order matters: instructors and rooms first, then courses (links to instructor), then requests (links to course/room)
        loadInstructors(instructorsPath);
        loadRooms(roomsPath);
        loadCourses(coursesPath);
        loadRequests(constraintsPath);

        dataLoaded = !instructors.isEmpty() && !rooms.isEmpty() && !courses.isEmpty();

        System.out.println("Input data loading completed:");
        System.out.println("  Instructors loaded : " + instructors.size());
        System.out.println("  Rooms loaded       : " + rooms.size());
        System.out.println("  Courses loaded     : " + courses.size());
        System.out.println("  Requests loaded    : " + requests.size());
        System.out.println("  Warnings           : " + warnings.size());

        if (!warnings.isEmpty()) {
            System.out.println("\nInput Warnings:");
            for (String w : warnings) {
                System.out.println("  [WARNING] " + w);
            }
        }
    }

    public List<Instructor> loadInstructors(String path) {
        List<Instructor> loaded = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) {
            warnings.add("Missing file: " + path);
            return loaded;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (lineNum == 1 && isHeaderLine(trimmed, "instructorid", "id")) {
                    continue;
                }

                String[] parts = trimmed.split(",", -1);
                if (parts.length < 2) {
                    warnings.add(path + " (line " + lineNum + "): Incomplete instructor record -> " + trimmed);
                    continue;
                }

                String id = parts[0].trim();
                String name = parts[1].trim();
                if (id.isEmpty() || name.isEmpty()) {
                    warnings.add(path + " (line " + lineNum + "): Missing instructor ID or name.");
                    continue;
                }

                String key = id.toUpperCase();
                if (instructorMap.containsKey(key)) {
                    warnings.add(path + " (line " + lineNum + "): Duplicate instructorId '" + id + "', skipped.");
                    continue;
                }

                Instructor instructor = new Instructor(id, name);

                // Column 3 (optional): unavailableDays / unavailableSlots
                if (parts.length >= 3 && !parts[2].trim().isEmpty()) {
                    parseAndAddSlots(parts[2].trim(), instructor, true, path, lineNum);
                }

                // Column 4 (optional): preferredSlots
                if (parts.length >= 4 && !parts[3].trim().isEmpty()) {
                    parseAndAddSlots(parts[3].trim(), instructor, false, path, lineNum);
                }

                loaded.add(instructor);
                instructors.add(instructor);
                instructorMap.put(key, instructor);
            }
        } catch (IOException e) {
            warnings.add("Error reading " + path + ": " + e.getMessage());
        }

        return loaded;
    }

    public List<Room> loadRooms(String path) {
        List<Room> loaded = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) {
            warnings.add("Missing file: " + path);
            return loaded;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (lineNum == 1 && isHeaderLine(trimmed, "roomid", "id")) {
                    continue;
                }

                String[] parts = trimmed.split(",", -1);
                if (parts.length < 4) {
                    warnings.add(path + " (line " + lineNum + "): Incomplete room record -> " + trimmed);
                    continue;
                }

                // Expected format: roomId, roomName, capacity, roomType [, unavailableSlots]
                String roomId = parts[0].trim();
                String roomName = parts[1].trim();
                String capStr = parts[2].trim();
                String roomType = parts[3].trim();

                if (roomId.isEmpty() || roomType.isEmpty()) {
                    warnings.add(path + " (line " + lineNum + "): Missing roomId or roomType.");
                    continue;
                }

                String key = roomId.toUpperCase();
                if (roomMap.containsKey(key)) {
                    warnings.add(path + " (line " + lineNum + "): Duplicate roomId '" + roomId + "', skipped.");
                    continue;
                }

                int capacity;
                try {
                    capacity = Integer.parseInt(capStr);
                } catch (NumberFormatException e) {
                    warnings.add(path + " (line " + lineNum + "): Invalid capacity '" + capStr + "', skipped.");
                    continue;
                }

                if (capacity <= 0) {
                    warnings.add(path + " (line " + lineNum + "): Capacity must be positive (" + capacity + "), skipped.");
                    continue;
                }

                if (!isValidRoomType(roomType)) {
                    warnings.add(path + " (line " + lineNum + "): Invalid roomType '" + roomType + "', skipped.");
                    continue;
                }

                Room room = new Room(roomId, roomName, roomType, capacity);

                // Optional 5th column: unavailableSlots
                if (parts.length >= 5 && !parts[4].trim().isEmpty()) {
                    parseAndAddRoomSlots(parts[4].trim(), room, path, lineNum);
                }

                loaded.add(room);
                rooms.add(room);
                roomMap.put(key, room);
            }
        } catch (IOException e) {
            warnings.add("Error reading " + path + ": " + e.getMessage());
        }

        return loaded;
    }

    public List<Course> loadCourses(String path) {
        List<Course> loaded = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) {
            warnings.add("Missing file: " + path);
            return loaded;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (lineNum == 1 && isHeaderLine(trimmed, "courseid", "code")) {
                    continue;
                }

                String[] parts = trimmed.split(",", -1);
                if (parts.length < 8) {
                    warnings.add(path + " (line " + lineNum + "): Incomplete course record -> " + trimmed);
                    continue;
                }

                // Expected format: courseId, courseName, yearGroup, instructorId, expectedStudents, requiredRoomType, theoryHours, labHours
                String courseId = parts[0].trim();
                String courseName = parts[1].trim();
                String yearStr = parts[2].trim();
                String instructorId = parts[3].trim();
                String studentsStr = parts[4].trim();
                String requiredRoomType = parts[5].trim();
                String theoryStr = parts[6].trim();
                String labStr = parts[7].trim();

                if (courseId.isEmpty() || courseName.isEmpty()) {
                    warnings.add(path + " (line " + lineNum + "): Missing courseId or courseName.");
                    continue;
                }

                String courseKey = courseId.toUpperCase();
                if (courseMap.containsKey(courseKey)) {
                    warnings.add(path + " (line " + lineNum + "): Duplicate courseId '" + courseId + "', skipped.");
                    continue;
                }

                Instructor instructor = instructorMap.get(instructorId.toUpperCase());
                if (instructor == null) {
                    warnings.add(path + " (line " + lineNum + "): Unknown instructorId '" + instructorId + "' for course " + courseId + ", skipped.");
                    continue;
                }

                int yearGroup;
                int expectedStudents;
                int theoryHours;
                int labHours;
                try {
                    yearGroup = Integer.parseInt(yearStr);
                    expectedStudents = Integer.parseInt(studentsStr);
                    theoryHours = Integer.parseInt(theoryStr);
                    labHours = Integer.parseInt(labStr);
                } catch (NumberFormatException e) {
                    warnings.add(path + " (line " + lineNum + "): Invalid numeric field in course '" + courseId + "', skipped.");
                    continue;
                }

                if (yearGroup < 1 || yearGroup > 4) {
                    warnings.add(path + " (line " + lineNum + "): yearGroup must be 1-4 (" + yearGroup + "), skipped.");
                    continue;
                }

                if (expectedStudents <= 0) {
                    warnings.add(path + " (line " + lineNum + "): expectedStudents must be positive (" + expectedStudents + "), skipped.");
                    continue;
                }

                if (theoryHours < 0 || labHours < 0 || (theoryHours == 0 && labHours == 0)) {
                    warnings.add(path + " (line " + lineNum + "): Invalid theory/lab hours for " + courseId + ", skipped.");
                    continue;
                }

                if (!isValidRoomType(requiredRoomType)) {
                    warnings.add(path + " (line " + lineNum + "): Invalid requiredRoomType '" + requiredRoomType + "' for " + courseId + ", skipped.");
                    continue;
                }

                Course course = new Course(
                        courseId,
                        courseName,
                        yearGroup,
                        instructor,
                        theoryHours,
                        labHours,
                        expectedStudents,
                        requiredRoomType
                );

                loaded.add(course);
                courses.add(course);
                courseMap.put(courseKey, course);
            }
        } catch (IOException e) {
            warnings.add("Error reading " + path + ": " + e.getMessage());
        }

        return loaded;
    }

    public List<SpecialRequest> loadRequests(String path) {
        List<SpecialRequest> loaded = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) {
            warnings.add("Missing file: " + path);
            return loaded;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNum = 0;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (lineNum == 1 && isHeaderLine(trimmed, "constrainttype", "coursecode")) {
                    continue;
                }

                String[] parts = trimmed.split(",", -1);
                if (parts.length < 3) {
                    warnings.add(path + " (line " + lineNum + "): Incomplete constraint record -> " + trimmed);
                    continue;
                }

                // Expected format: constraintType, courseId, additionalInfo
                String constraintType = parts[0].trim();
                String courseId = parts[1].trim();
                String additionalInfo = parts[2].trim();

                String baseCourseCode = extractBaseCourseCode(courseId);
                if (!courseMap.containsKey(baseCourseCode.toUpperCase())) {
                    warnings.add(path + " (line " + lineNum + "): Unknown courseId '" + courseId + "' in constraint, skipped.");
                    continue;
                }

                if ("FIXED_TIME".equalsIgnoreCase(constraintType)) {
                    TimeSlot slot = parseFixedTimeSlot(additionalInfo);
                    if (slot == null) {
                        warnings.add(path + " (line " + lineNum + "): Invalid FIXED_TIME value '" + additionalInfo + "', skipped.");
                        continue;
                    }
                    SpecialRequest req = new SpecialRequest(courseId, "FIXED_TIME", true, slot, null);
                    loaded.add(req);
                    requests.add(req);
                } else if ("SPECIFIC_ROOM".equalsIgnoreCase(constraintType)) {
                    Room room = roomMap.get(additionalInfo.toUpperCase());
                    if (room == null) {
                        warnings.add(path + " (line " + lineNum + "): Unknown roomId '" + additionalInfo + "' in SPECIFIC_ROOM constraint, skipped.");
                        continue;
                    }
                    // Use exact canonical room ID from rooms.csv so Scheduler's .equals() matches
                    SpecialRequest req = new SpecialRequest(courseId, "SPECIFIC_ROOM", true, null, room.getId());
                    loaded.add(req);
                    requests.add(req);
                } else if ("LAB_BEFORE_THEORY".equalsIgnoreCase(constraintType)) {
                    SpecialRequest req = new SpecialRequest(courseId, "LAB_BEFORE_THEORY", false, null, null);
                    loaded.add(req);
                    requests.add(req);
                } else {
                    warnings.add(path + " (line " + lineNum + "): Unknown constraintType '" + constraintType + "', skipped.");
                }
            }
        } catch (IOException e) {
            warnings.add("Error reading " + path + ": " + e.getMessage());
        }

        return loaded;
    }

    public List<Session> buildSessionsWithRequests() {
        List<Session> allSessions = new ArrayList<>();
        for (Course course : courses) {
            allSessions.addAll(course.createTheoryAndLabSessions());
        }

        for (SpecialRequest req : requests) {
            if ("FIXED_TIME".equalsIgnoreCase(req.getRequestType())
                    || "SPECIFIC_ROOM".equalsIgnoreCase(req.getRequestType())
                    ||  "LAB_BEFORE_THEORY".equalsIgnoreCase(req.getRequestType())) {
                boolean applied = req.applyToSessions(allSessions, rooms);
                if (!applied) {
                    String warning = "Could not apply special request: " + req;

                    if (!warnings.contains(warning)) {
                        warnings.add(warning);
                    }
                   
                }
            }
        }

        return allSessions;
    }

    private void parseAndAddSlots(String raw, Instructor instructor, boolean isUnavailable, String path, int lineNum) {
        if ("NONE".equalsIgnoreCase(raw)) {
            return;
        }
        String[] entries = raw.split("[;|]");
        for (String entry : entries) {
            String token = entry.trim();
            if (token.isEmpty() || "NONE".equalsIgnoreCase(token)) {
                continue;
            }
            TimeSlot slot = parseAvailabilitySlot(token);
            if (slot == null) {
                warnings.add(path + " (line " + lineNum + "): Invalid time/day entry '" + token + "' for instructor " + instructor.getId());
                continue;
            }
            if (isUnavailable) {
                instructor.addUnavailableSlot(slot);
            } else {
                instructor.addPreferredSlot(slot);
            }
        }
    }

    private void parseAndAddRoomSlots(String raw, Room room, String path, int lineNum) {
        if ("NONE".equalsIgnoreCase(raw)) {
            return;
        }
        String[] entries = raw.split("[;|]");
        for (String entry : entries) {
            String token = entry.trim();
            if (token.isEmpty() || "NONE".equalsIgnoreCase(token)) {
                continue;
            }
            TimeSlot slot = parseAvailabilitySlot(token);
            if (slot == null) {
                warnings.add(path + " (line " + lineNum + "): Invalid unavailable slot '" + token + "' for room " + room.getId());
                continue;
            }
            room.addUnavailableSlot(slot);
        }
    }

    private TimeSlot parseAvailabilitySlot(String token) {
        String[] parts = token.split("\\s+");
        if (parts.length == 1) {
            String day = normalizeWeekday(parts[0]);
            if (day == null) {
                return null;
            }
            // Full working day: 09:00 to 17:00 (8 hours)
            return new TimeSlot(day, 9, 8);
        }
        if (parts.length == 2) {
            String day = normalizeWeekday(parts[0]);
            if (day == null) {
                return null;
            }
            return parseTimeRangeOrSingleHour(day, parts[1], false);
        }
        return null;
    }

    private TimeSlot parseFixedTimeSlot(String raw) {
        String[] parts = raw.trim().split("\\s+", 2);
        if (parts.length < 2) {
            return null;
        }
        String day = normalizeWeekday(parts[0]);
        if (day == null) {
            return null;
        }
        return parseTimeRangeOrSingleHour(day, parts[1], true);
    }

    private TimeSlot parseTimeRangeOrSingleHour(String day, String timePart, boolean allowZeroDuration) {
        try {
            if (timePart.contains("-")) {
                String[] bounds = timePart.split("-", -1);
                if (bounds.length != 2) {
                    return null;
                }
                int start = parseHour(bounds[0]);
                int end = parseHour(bounds[1]);
                int duration = end - start;
                if (start < 0 || end > 23 || end <= start) {
                    return null;
                }
                return new TimeSlot(day, start, duration);
            } else {
                int start = parseHour(timePart);
                if (start < 0 || start > 23) {
                    return null;
                }
                // duration = 0 signals SpecialRequest.applyToSession() to use session.getDurationHours()
                return new TimeSlot(day, start, allowZeroDuration ? 0 : 1);
            }
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int parseHour(String text) {
    String hour = text.trim();

        if (!hour.matches("[0-9]{1,2}(:00)?")) {
            throw new NumberFormatException("Invalid hour.");
        }

        return Integer.parseInt(hour.replace(":00", ""));

    }

    private String normalizeWeekday(String rawDay) {
        if (rawDay == null) {
            return null;
        }
        String d = rawDay.trim();
        if ("Monday".equalsIgnoreCase(d)) return "Monday";
        if ("Tuesday".equalsIgnoreCase(d)) return "Tuesday";
        if ("Wednesday".equalsIgnoreCase(d)) return "Wednesday";
        if ("Thursday".equalsIgnoreCase(d)) return "Thursday";
        if ("Friday".equalsIgnoreCase(d)) return "Friday";
        return null;
    }

    private boolean isValidRoomType(String roomType) {
        return "Classroom".equalsIgnoreCase(roomType)
                || "Laboratory".equalsIgnoreCase(roomType)
                || "THEORY".equalsIgnoreCase(roomType)
                || "LAB".equalsIgnoreCase(roomType);
    }

    private boolean isHeaderLine(String line, String... headerPrefixes) {
        String lower = line.toLowerCase(Locale.ROOT);
        for (String prefix : headerPrefixes) {
            if (lower.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private String extractBaseCourseCode(String id) {
        if (id == null) {
            return "";
        }
        String upper = id.toUpperCase();
        if (upper.endsWith("-T") || upper.endsWith("-L")) {
            return id.substring(0, id.length() - 2);
        }
        return id;
    }

    private String resolveDataDir() {
        File direct = new File("data");
        if (direct.exists() && direct.isDirectory()) {
            return "data";
        }
        File parent = new File("../data");
        if (parent.exists() && parent.isDirectory()) {
            return "../data";
        }
        return "data";
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public List<Instructor> getInstructors() {
        return instructors;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public List<SpecialRequest> getRequests() {
        return requests;
    }

    public boolean isDataLoaded() {
        return dataLoaded;
    }
}
