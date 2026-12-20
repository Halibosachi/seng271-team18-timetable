import model.*;
import java.util.List;

/** Run with java -cp out SchedulerAssignmentTest after compiling src and tests. */
public class SchedulerAssignmentTest {
    private static final Scheduler scheduler = new Scheduler(new ConstraintChecker());
    private static final Room small = new Room("C101", "Classroom", 30);
    private static final Room large = new Room("C102", "Classroom", 60);
    private static final Room lab = new Room("L101", "Laboratory", 60);
    private static int passed;

    private static Session newTheory() {
        Instructor instructor = new Instructor("I1", "Ali");
        Course course = new Course("SENG201", "Data Structures", 2, instructor, 2, 0, 40, "Classroom");
        return course.createTheoryAndLabSessions().get(0);
    }

    private static void check(String name, boolean ok) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS " + name);
        passed++;
    }

    private static void expectFailure(String name, Session session, List<Room> rooms,
                                      String type, String reason) {
        Timetable tt = scheduler.generateTimetable(List.of(session), rooms);
        check(name, tt.getScheduledSessions().isEmpty()
                && tt.getUnscheduledSessions().equals(List.of(session))
                && type.equals(session.getProblemType())
                && session.getUnscheduledReason() != null
                && session.getUnscheduledReason().contains(reason)
                && session.getAssignedSlot() == null && session.getAssignedRoom() == null
                && !session.isScheduled());
    }

    public static void main(String[] args) {
        expectFailure("Capacity before type", newTheory(), List.of(small, lab), "NO ROOM", "HC-05");
        expectFailure("Capacity after type", newTheory(), List.of(lab, small), "NO ROOM", "HC-05");
        expectFailure("No classroom", newTheory(), List.of(lab), "NO ROOM", "HC-06");
        expectFailure("No rooms", newTheory(), List.of(), "NO ROOM", "No suitable room");

        TimeSlot monday = new TimeSlot("Monday", 9, 2);
        Room closed = new Room("C103", "Classroom", 60);
        closed.addUnavailableSlot(monday);
        Session fixed = newTheory();
        fixed.setFixedSlot(monday);
        expectFailure("Availability before capacity", fixed, List.of(closed, small, lab), "NO ROOM", "HC-09");
        expectFailure("Availability after capacity", fixed, List.of(lab, small, closed), "NO ROOM", "HC-09");
        fixed.getCourse().getInstructor().addUnavailableSlot(monday);
        expectFailure("Invalid time before room shortage", fixed, List.of(small), "CONSTRAINT", "HC-07");

        Session specific = newTheory();
        specific.setRequiredRoomId("C101");
        expectFailure("Mandatory room too small", specific, List.of(large, small), "CONSTRAINT", "HC-05");
        expectFailure("Mandatory room missing", specific, List.of(large), "CONSTRAINT", "C101");

        Session flexible = newTheory();
        flexible.getCourse().getInstructor().addUnavailableSlot(monday);
        Timetable tt = scheduler.generateTimetable(List.of(flexible), List.of(small, large));
        check("Next valid slot and room", flexible.getAssignedRoom() == large
                && flexible.getAssignedSlot().getStartHour() == 11 && tt.getUnscheduledSessions().isEmpty());
        check("Removal", scheduler.removeAssignment(flexible, tt) && !flexible.isScheduled()
                && "MANUAL_REMOVAL".equals(flexible.getProblemType()));
        check("Second removal rejected", !scheduler.removeAssignment(flexible, tt)
                && tt.getUnscheduledSessions().size() == 1);

        Session reused = newTheory();
        List<Session> sessions = List.of(reused);
        scheduler.generateTimetable(sessions, List.of(large));
        check("Initially scheduled", reused.isScheduled());
        expectFailure("Reused session clears old room and slot", reused, List.of(small), "NO ROOM", "HC-05");
        scheduler.generateTimetable(sessions, List.of(large));
        check("Reassignment clears previous failure", reused.isScheduled()
                && reused.getUnscheduledReason() == null && reused.getProblemType() == null);
        System.out.println("All " + passed + " checks passed.");
    }
}
