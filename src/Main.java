import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.Room;
import model.Session;
import model.TimeSlot;
import model.Timetable;

public class Main {
    private Scanner scanner;
    private DataLoader dataLoader;
    private Timetable timetable;
    private Scheduler scheduler;
    private ReportGenerator reportGenerator;
    private boolean timetableGenerated;

    public Main() {
        this.scanner = new Scanner(System.in);
        this.dataLoader = new DataLoader();
        this.timetable = new Timetable();
        this.scheduler = new Scheduler(new ConstraintChecker());
        this.reportGenerator = new ReportGenerator("output");
        this.timetableGenerated = false;
    }

    public static void main(String[] args) {
        Main app = new Main();
        app.runMenu();
    }

    public void runMenu() {
        int choice = -1;
        while (choice != 0) {
            printMenu();
            if (!scanner.hasNextLine()) {
                break;
            }
            String line = scanner.nextLine().trim();
            try {
                choice = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number between 0 and 8.");
                continue;
            }

            switch (choice) {
                case 1 -> handleLoadData();
                case 2 -> handleGenerateTimetable();
                case 3 -> handleViewByYear();
                case 4 -> {
                    if (checkTimetableReady()) {
                        reportGenerator.printAllScheduled(timetable);
                    }
                }
                case 5 -> {
                    if (checkTimetableReady()) {
                        reportGenerator.printUnscheduledAndWarnings(timetable);
                        if (!dataLoader.getWarnings().isEmpty()) {
                            System.out.println("\n--- INPUT DATA WARNINGS ---");
                            for (String w : dataLoader.getWarnings()) {
                                System.out.println("  [WARNING] " + w);
                            }
                        }
                    }
                }
                case 6 -> handleModifySession();
                case 7 -> handleClassroomRequestEmail();
                case 8 -> {
                    if (checkTimetableReady()) {
                        reportGenerator.saveTimetableToFile(timetable, "output/timetable.txt");
                    }
                }
                case 0 -> System.out.println("Goodbye.");
                default -> System.out.println("Unknown option: " + choice + ". Please select 0-8.");
            }
        }
        scanner.close();
    }

    private void handleLoadData() {
        dataLoader.loadInputData();
        timetableGenerated = false;
    }

    private void handleGenerateTimetable() {
        if (!dataLoader.isDataLoaded()) {
            System.out.println("Please load input data first (Option 1).");
            return;
        }
        List<Session> sessions = dataLoader.buildSessionsWithRequests();
        timetable = scheduler.generateTimetable(sessions, dataLoader.getRooms());
        timetableGenerated = true;
        reportGenerator.generateTimetableAndConflictReport(timetable);
    }

    private void handleViewByYear() {
        if (!checkTimetableReady()) {
            return;
        }
        System.out.print("Enter year group (1-4): ");
        String yrLine = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        try {
            int year = Integer.parseInt(yrLine);
            if (year < 1 || year > 4) {
                System.out.println("Invalid year group. Please enter 1, 2, 3, or 4.");
                return;
            }
            reportGenerator.printYearTimetable(timetable, year);
        } catch (NumberFormatException e) {
            System.out.println("Invalid year group. Please enter 1, 2, 3, or 4.");
        }
    }

    private void handleModifySession() {
        if (!checkTimetableReady()) {
            return;
        }
        List<Session> scheduled = timetable.getScheduledSessions();
        if (scheduled.isEmpty()) {
            System.out.println("No scheduled sessions available to modify or remove.");
            return;
        }

        System.out.println("\n--- SCHEDULED SESSIONS ---");
        for (int i = 0; i < scheduled.size(); i++) {
            Session s = scheduled.get(i);
            String slotStr = s.getAssignedSlot() != null ? s.getAssignedSlot().toString() : "N/A";
            String roomStr = s.getAssignedRoom() != null ? s.getAssignedRoom().getId() : "N/A";
            System.out.println("  " + (i + 1) + ". " + s.getSessionId()
                    + " (" + s.getCourse().getTitle() + ") | " + slotStr + " | Room: " + roomStr);
        }

        System.out.print("Select a session (1-" + scheduled.size() + ", or 0 to cancel): ");
        String selLine = scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
        int idx;
        try {
            idx = Integer.parseInt(selLine) - 1;
        } catch (NumberFormatException e) {
            System.out.println("Invalid selection.");
            return;
        }
        if (idx == -1) {
            System.out.println("Operation cancelled.");
            return;
        }
        if (idx < 0 || idx >= scheduled.size()) {
            System.out.println("Invalid selection.");
            return;
        }

        Session selectedSession = scheduled.get(idx);

        System.out.println("\nChoose action for " + selectedSession.getSessionId() + ":");
        System.out.println("  1. Modify assignment (change time slot and/or room)");
        System.out.println("  2. Remove assignment");
        System.out.println("  0. Cancel");
        System.out.print("Select an action: ");
        String actionLine = scanner.hasNextLine() ? scanner.nextLine().trim() : "0";

        if ("1".equals(actionLine)) {
            System.out.print("Enter new day (Monday, Tuesday, Wednesday, Thursday, Friday): ");
            String day = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
            if (!isValidWeekday(day)) {
                System.out.println("Invalid day. Please enter Monday through Friday.");
                return;
            }

            System.out.print("Enter new start hour (9-" + (17 - selectedSession.getDurationHours()) + "): ");
            String hourLine = scanner.hasNextLine() ? scanner.nextLine().trim() : "";

            if (!hourLine.matches("[0-9]{1,2}(:00)?")) {
                System.out.println("Invalid hour. Use 9 or 09:00.");
                return;
            }

            int startHour = Integer.parseInt(hourLine.replace(":00", ""));

            if (startHour < 9 || startHour > 17 - selectedSession.getDurationHours()) {
                System.out.println("Invalid hour. Outside working hours.");
                return;
            }


            TimeSlot newSlot = new TimeSlot(normalizeWeekday(day), startHour, selectedSession.getDurationHours());

            List<Room> rooms = dataLoader.getRooms();
            System.out.println("\nAvailable Rooms:");
            for (int i = 0; i < rooms.size(); i++) {
                Room r = rooms.get(i);
                System.out.println("  " + (i + 1) + ". " + r.getId()
                        + " (" + r.getType() + ", capacity=" + r.getCapacity() + ")");
            }
            System.out.print("Select new room (1-" + rooms.size() + "): ");
            String roomLine = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
            int roomIdx;
            try {
                roomIdx = Integer.parseInt(roomLine) - 1;
            } catch (NumberFormatException e) {
                System.out.println("Invalid room selection.");
                return;
            }
            if (roomIdx < 0 || roomIdx >= rooms.size()) {
                System.out.println("Invalid room selection.");
                return;
            }

            Room newRoom = rooms.get(roomIdx);
            boolean modified = scheduler.modifyAssignment(selectedSession, newSlot, newRoom, timetable);
            if (modified) {
                System.out.println("Assignment updated successfully: " + selectedSession.getSessionId()
                        + " -> " + newSlot + " in " + newRoom.getId());
            } else {
                System.out.println("Could not modify assignment: hard constraints or session requirements were violated.");
            }
        } else if ("2".equals(actionLine)) {
            boolean removed = scheduler.removeAssignment(selectedSession, timetable);
            if (removed) {
                System.out.println("Assignment removed successfully: " + selectedSession.getSessionId());
            } else {
                System.out.println("Could not remove assignment for " + selectedSession.getSessionId() + ".");
            }
        } else {
            System.out.println("Operation cancelled.");
        }
    }

    private void handleClassroomRequestEmail() {
        if (!checkTimetableReady()) {
            return;
        }
        List<Session> noRoomSessions = new ArrayList<>();
        for (Session s : timetable.getUnscheduledSessions()) {
            if ("NO ROOM".equalsIgnoreCase(s.getProblemType())) {
                noRoomSessions.add(s);
            }
        }

        if (noRoomSessions.isEmpty()) {
            System.out.println("No unscheduled sessions with 'NO ROOM' status available for classroom request.");
            return;
        }

        System.out.println("\nSelect an unscheduled session (NO ROOM):");
        for (int i = 0; i < noRoomSessions.size(); i++) {
            Session s = noRoomSessions.get(i);
            System.out.println("  " + (i + 1) + ". " + s.getSessionId()
                    + " (" + s.getCourse().getTitle() + ", " + s.getCourse().getStudentCount() + " students)");
        }
        System.out.print("Enter number (1-" + noRoomSessions.size() + "): ");
        String sel = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        try {
            int idx = Integer.parseInt(sel) - 1;
            if (idx < 0 || idx >= noRoomSessions.size()) {
                System.out.println("Invalid selection.");
                return;
            }
            Session chosen = noRoomSessions.get(idx);
            String emailContent = reportGenerator.generateClassroomRequestEmail(chosen);
            System.out.println("\n" + emailContent);
            reportGenerator.saveEmailToFile(emailContent, chosen.getSessionId());
        } catch (NumberFormatException e) {
            System.out.println("Invalid selection.");
        }
    }

    private boolean isValidWeekday(String day) {
        return normalizeWeekday(day) != null;
    }

    private String normalizeWeekday(String day) {
        if (day == null) {
            return null;
        }
        if ("Monday".equalsIgnoreCase(day)) return "Monday";
        if ("Tuesday".equalsIgnoreCase(day)) return "Tuesday";
        if ("Wednesday".equalsIgnoreCase(day)) return "Wednesday";
        if ("Thursday".equalsIgnoreCase(day)) return "Thursday";
        if ("Friday".equalsIgnoreCase(day)) return "Friday";
        return null;
    }

    private boolean checkTimetableReady() {
        if (!timetableGenerated) {
            System.out.println("Please generate the timetable first (Option 1 -> Option 2).");
            return false;
        }
        return true;
    }

    private void printMenu() {
        System.out.println("\n====================================================");
        System.out.println("DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM");
        System.out.println("Software Engineering Department");
        System.out.println("====================================================");
        System.out.println("1. Load input data");
        System.out.println("2. Generate timetable automatically");
        System.out.println("3. View timetable by year group");
        System.out.println("4. View all scheduled sessions");
        System.out.println("5. View unscheduled sessions and warnings");
        System.out.println("6. Modify / remove an assignment");
        System.out.println("7. Generate classroom request email");
        System.out.println("8. Save timetable to file");
        System.out.println("0. Exit");
        System.out.print("Select an option: ");
    }
}
