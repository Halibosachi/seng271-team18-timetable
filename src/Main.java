import java.util.ArrayList;
import java.util.Scanner;
import model.Room;
import model.Session;
import model.Timetable;

public class Main {
    private Scanner scanner;
    private DataLoader dataLoader;
    private Timetable timetable;
    private Scheduler scheduler;
    private ReportGenerator reportGenerator;

    public Main() {
        this.scanner = new Scanner(System.in);
        this.dataLoader = new DataLoader();
        this.timetable = new Timetable();
        this.scheduler = new Scheduler(new ConstraintChecker());
        this.reportGenerator = new ReportGenerator("output");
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
                case 2 -> {
                    timetable = scheduler.generateTimetable(new ArrayList<Session>(), new ArrayList<Room>());
                    reportGenerator.generateTimetableAndConflictReport(timetable);
                }
                case 3 -> {
                    System.out.print("Enter year group (1-4): ");
                    String yrLine = scanner.hasNextLine() ? scanner.nextLine().trim() : "1";
                    try {
                        int year = Integer.parseInt(yrLine);
                        reportGenerator.printYearTimetable(timetable, year);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid year group. Please enter 1, 2, 3, or 4.");
                    }
                }
                case 4 -> reportGenerator.printAllScheduled(timetable);
                case 5 -> reportGenerator.printUnscheduledAndWarnings(timetable);
                case 6 -> handleModifySession();
                case 7 -> System.out.println("Generate classroom request email: not implemented yet (Code v1 skeleton).");
                case 8 -> reportGenerator.saveTimetableToFile(timetable, "output/timetable.txt");
                case 0 -> System.out.println("Goodbye.");
                default -> System.out.println("Unknown option: " + choice + ". Please select 0-8.");
            }
        }
    }

    private void handleLoadData() {
        dataLoader.loadInputData();
    }

    private void handleModifySession() {
        System.out.println("Modify / remove an assignment: not implemented yet (Code v1 skeleton).");
    }

    private void printMenu() {
        System.out.println("====================================================");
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
