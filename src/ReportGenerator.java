import model.Session;
import model.Timetable;

public class ReportGenerator {
    private String outputDir;

    public ReportGenerator() {
        this("output");
    }

    public ReportGenerator(String outputDir) {
        this.outputDir = outputDir;
    }

    public void generateTimetableAndConflictReport(Timetable tt) {
        System.out.println("Generating timetable and conflict report (skeleton for Code v1)...");
    }

    public void printYearTimetable(Timetable tt, int year) {
        System.out.println("=== WEEKLY TIMETABLE - YEAR " + year + " (skeleton for Code v1) ===");
    }

    public void printAllScheduled(Timetable tt) {
        System.out.println("=== ALL SCHEDULED SESSIONS (skeleton for Code v1) ===");
    }

    public void printUnscheduledAndWarnings(Timetable tt) {
        System.out.println("=== UNSCHEDULED SESSIONS AND WARNINGS (skeleton for Code v1) ===");
    }

    public String generateClassroomRequestEmail(Session s) {
        return "Subject: Classroom Request\nDear Student Affairs Office,\n...";
    }

    public void saveEmailToFile(String content, String code) {
        System.out.println("Saving classroom request email for " + code + " to " + outputDir + "/");
    }

    public void saveTimetableToFile(Timetable tt, String path) {
        System.out.println("Saving timetable to " + path + " (skeleton for Code v1)...");
    }
}
