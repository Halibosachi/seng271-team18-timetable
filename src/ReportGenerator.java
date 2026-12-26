import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.Course;
import model.Room;
import model.Session;
import model.TimeSlot;
import model.Timetable;

public class ReportGenerator {
    private static final String[] DAYS = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
    private String outputDir;

    public ReportGenerator() {
        this("output");
    }

    public ReportGenerator(String outputDir) {
        this.outputDir = outputDir;
    }

    public void generateTimetableAndConflictReport(Timetable tt) {
        if (tt == null) {
            System.out.println("No timetable has been generated yet.");
            return;
        }
        System.out.println("\n======================================================================");
        System.out.println("TIMETABLE & CONFLICT SUMMARY REPORT");
        System.out.println("======================================================================");
        System.out.println("Scheduled sessions   : " + tt.getScheduledSessions().size());
        System.out.println("Unscheduled sessions : " + tt.getUnscheduledSessions().size());
        System.out.println("Soft warnings        : " + tt.getSoftWarnings().size());

        printAllScheduled(tt);
        printUnscheduledAndWarnings(tt);
    }

    public void printYearTimetable(Timetable tt, int year) {
        if (tt == null) {
            System.out.println("No timetable has been generated yet.");
            return;
        }
        System.out.println(buildYearTimetableText(tt, year));
    }

    public void printAllScheduled(Timetable tt) {
        if (tt == null) {
            System.out.println("No timetable has been generated yet.");
            return;
        }
        System.out.println(buildAllScheduledText(tt));
    }

    public void printUnscheduledAndWarnings(Timetable tt) {
        if (tt == null) {
            System.out.println("No timetable has been generated yet.");
            return;
        }
        System.out.println(buildUnscheduledAndWarningsText(tt));
    }

    public String generateClassroomRequestEmail(Session s) {
        if (s == null || s.getCourse() == null) {
            return "No valid session selected for classroom request.";
        }
        Course c = s.getCourse();
        String roomTypeNeeded = "LAB".equalsIgnoreCase(s.getKind()) ? "Laboratory" : "Classroom";
        String requestedTime = s.hasFixedTime()
                ? s.getFixedSlot().toString()
                : "Any available " + s.getDurationHours() + "-hour consecutive slot (Mon-Fri, 09:00-17:00)";

        StringBuilder sb = new StringBuilder();
        sb.append("Subject: Classroom Request for ").append(c.getCode())
          .append(" (").append(s.getSessionId()).append(")\n\n");
        sb.append("Dear Student Affairs Office,\n\n");
        sb.append("During automatic timetable scheduling for the Software Engineering Department, ");
        sb.append("we could not assign a suitable room for the following course session:\n\n");
        sb.append("  Course Code        : ").append(c.getCode()).append(" - ").append(c.getTitle()).append("\n");
        sb.append("  Session            : ").append(s.getSessionId()).append(" (").append(s.getKind()).append(")\n");
        sb.append("  Year Group         : Year ").append(c.getYearGroup()).append("\n");
        sb.append("  Instructor         : ").append(c.getInstructor().getName()).append("\n");
        sb.append("  Expected Students  : ").append(c.getStudentCount()).append("\n");
        sb.append("  Required Room Type : ").append(roomTypeNeeded).append("\n");
        sb.append("  Requested Time     : ").append(requestedTime).append("\n");
        if (s.getUnscheduledReason() != null) {
            sb.append("  Scheduling Note    : ").append(s.getUnscheduledReason()).append("\n");
        }
        sb.append("\nWe kindly request an available ").append(roomTypeNeeded.toLowerCase())
          .append(" with capacity for at least ").append(c.getStudentCount()).append(" students.\n\n");
        sb.append("Best regards,\n");
        sb.append("Department Course Timetable Coordinator\n");
        return sb.toString();
    }

    public void saveEmailToFile(String content, String code) {
        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String fileName = "classroom_request_" + code + ".txt";
        File outFile = new File(dir, fileName);
        try (PrintWriter writer = new PrintWriter(new FileWriter(outFile))) {
            writer.print(content);
            System.out.println("Classroom request email saved to: " + outFile.getPath());
        } catch (IOException e) {
            System.out.println("Error saving email file: " + e.getMessage());
        }
    }

    public void saveTimetableToFile(Timetable tt, String path) {
        if (tt == null) {
            System.out.println("No timetable to save.");
            return;
        }
        File outFile = new File(path);
        File parent = outFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(outFile))) {
            writer.println("DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM - EXPORT");
            writer.println(buildAllScheduledText(tt));
            for (int year = 1; year <= 4; year++) {
                writer.println(buildYearTimetableText(tt, year));
            }
            writer.println(buildUnscheduledAndWarningsText(tt));
            System.out.println("Timetable report saved to: " + outFile.getPath());
        } catch (IOException e) {
            System.out.println("Error saving timetable to file: " + e.getMessage());
        }
    }

    private String buildYearTimetableText(Timetable tt, int year) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n==========================================================================================\n");
        sb.append("WEEKLY TIMETABLE - YEAR ").append(year).append("\n");
        sb.append("==========================================================================================\n");

        List<Session> yearSessions = new ArrayList<>();
        for (Session s : tt.getScheduledSessions()) {
            if (s.getCourse() != null && s.getCourse().getYearGroup() == year && s.getAssignedSlot() != null) {
                yearSessions.add(s);
            }
        }

        if (yearSessions.isEmpty()) {
            sb.append("No scheduled sessions for Year ").append(year).append(".\n");
            return sb.toString();
        }

        sb.append(String.format("%-12s | %-16s | %-16s | %-16s | %-16s | %-16s%n",
                "Time", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"));
        sb.append("-------------+------------------+------------------+------------------+------------------+------------------\n");

        for (int hour = 9; hour < 17; hour++) {
            String timeLabel = String.format("%02d:00-%02d:00", hour, hour + 1);
            String[] cols = new String[5];
            for (int d = 0; d < DAYS.length; d++) {
                cols[d] = "-";
                for (Session s : yearSessions) {
                    TimeSlot slot = s.getAssignedSlot();
                    if (slot.getDay().equalsIgnoreCase(DAYS[d])
                            && hour >= slot.getStartHour()
                            && hour < slot.getEndHour()) {
                        String roomCode = s.getAssignedRoom() != null ? s.getAssignedRoom().getId() : "?";
                        cols[d] = s.getSessionId() + " (" + roomCode + ")";
                        break;
                    }
                }
            }
            sb.append(String.format("%-12s | %-16s | %-16s | %-16s | %-16s | %-16s%n",
                    timeLabel, cols[0], cols[1], cols[2], cols[3], cols[4]));
        }

        sb.append("\nSession Details (Year ").append(year).append("):\n");
        sortSessionsByTime(yearSessions);
        for (Session s : yearSessions) {
            Course c = s.getCourse();
            Room r = s.getAssignedRoom();
            sb.append(String.format("  - %-10s | %-38s | %-14s | %-21s | Room: %s (%s)%n",
                    s.getSessionId(),
                    c.getTitle(),
                    c.getInstructor().getName(),
                    s.getAssignedSlot().toString(),
                    r != null ? r.getId() : "N/A",
                    r != null ? r.getType() : "N/A"));
        }

        return sb.toString();
    }

    private String buildAllScheduledText(Timetable tt) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n--- ALL SCHEDULED SESSIONS ---\n");
        List<Session> scheduled = new ArrayList<>(tt.getScheduledSessions());
        if (scheduled.isEmpty()) {
            sb.append("No sessions are currently scheduled.\n");
            return sb.toString();
        }

        sortSessionsByTime(scheduled);
        sb.append(String.format("%-10s | %-22s | %-4s | %-14s | %-21s | %-16s%n",
                "Session", "Course", "Year", "Instructor", "Time Slot", "Room"));
        sb.append("-----------+------------------------+------+----------------+-----------------------+-----------------\n");

        for (Session s : scheduled) {
            Course c = s.getCourse();
            Room r = s.getAssignedRoom();
            TimeSlot slot = s.getAssignedSlot();
            sb.append(String.format("%-10s | %-22s | %-4d | %-14s | %-21s | %-16s%n",
                    s.getSessionId(),
                    truncate(c.getTitle(), 22),
                    c.getYearGroup(),
                    truncate(c.getInstructor().getName(), 14),
                    slot != null ? slot.toString() : "N/A",
                    r != null ? (r.getId() + " (" + r.getType() + ")") : "N/A"));
        }
        return sb.toString();
    }

    private String buildUnscheduledAndWarningsText(Timetable tt) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n--- UNSCHEDULED SESSIONS ---\n");
        List<Session> unscheduled = tt.getUnscheduledSessions();
        if (unscheduled.isEmpty()) {
            sb.append("All sessions were scheduled successfully.\n");
        } else {
            for (Session s : unscheduled) {
                Course c = s.getCourse();
                sb.append("  [")
                  .append(s.getProblemType() != null ? s.getProblemType() : "UNSCHEDULED")
                  .append("] ")
                  .append(s.getSessionId())
                  .append(" (").append(c.getTitle())
                  .append(", Year ").append(c.getYearGroup())
                  .append(", ").append(c.getStudentCount()).append(" students, ")
                  .append(s.getKind()).append(" ").append(s.getDurationHours()).append("h)");

                if (s.hasFixedTime()) {
                    sb.append(" [Fixed: ").append(s.getFixedSlot().toString()).append("]");
                }
                if (s.hasSpecificRoom()) {
                    sb.append(" [Room: ").append(s.getRequiredRoomId()).append("]");
                }
                sb.append("\n      Reason: ")
                  .append(s.getUnscheduledReason() != null ? s.getUnscheduledReason() : "No valid assignment found")
                  .append("\n");
            }
        }

        sb.append("\n--- SOFT-CONSTRAINT WARNINGS ---\n");
        List<String> warnings = tt.getSoftWarnings();
        if (warnings.isEmpty()) {
            sb.append("No soft-constraint warnings.\n");
        } else {
            for (String w : warnings) {
                sb.append("  [WARNING] ").append(w).append("\n");
            }
        }
        return sb.toString();
    }

    private void sortSessionsByTime(List<Session> sessions) {
        sessions.sort(Comparator
                .comparingInt((Session s) -> s.getAssignedSlot() != null ? dayIndex(s.getAssignedSlot().getDay()) : 99)
                .thenComparingInt(s -> s.getAssignedSlot() != null ? s.getAssignedSlot().getStartHour() : 99)
                .thenComparing(Session::getSessionId));
    }

    private int dayIndex(String day) {
        for (int i = 0; i < DAYS.length; i++) {
            if (DAYS[i].equalsIgnoreCase(day)) {
                return i;
            }
        }
        return 99;
    }

    private String truncate(String text, int maxLen) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, maxLen - 3) + "...";
    }
}
