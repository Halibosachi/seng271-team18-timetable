import java.util.List;
import java.util.Scanner;
import model.Session;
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
        System.out.println("Modify / remove an assignment: not implemented yet (planned for Code v5).");
    }

    private void handleClassroomRequestEmail() {
        if (!checkTimetableReady()) {
            return;
        }
        List<Session> unscheduled = timetable.getUnscheduledSessions();
        if (unscheduled.isEmpty()) {
            System.out.println("No unscheduled sessions available for classroom request.");
            return;
        }

        System.out.println("\nSelect an unscheduled session:");
        for (int i = 0; i < unscheduled.size(); i++) {
            Session s = unscheduled.get(i);
            System.out.println("  " + (i + 1) + ". " + s.getSessionId()
                    + " (" + s.getCourse().getTitle() + ", " + s.getCourse().getStudentCount() + " students)");
        }
        System.out.print("Enter number (1-" + unscheduled.size() + "): ");
        String sel = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        try {
            int idx = Integer.parseInt(sel) - 1;
            if (idx < 0 || idx >= unscheduled.size()) {
                System.out.println("Invalid selection.");
                return;
            }
            Session chosen = unscheduled.get(idx);
            String emailContent = reportGenerator.generateClassroomRequestEmail(chosen);
            System.out.println("\n" + emailContent);
            reportGenerator.saveEmailToFile(emailContent, chosen.getSessionId());
        } catch (NumberFormatException e) {
            System.out.println("Invalid selection.");
        }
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
