import model.*;
import java.util.List;
import java.util.ArrayList;

public class SchedulerTest {

    public static void main(String[] args) {

        // 1. Create instructor
        Instructor instructor =
            new Instructor("INS01", "Ali");

        // 2. Create rooms
        Room room = new Room("C105", "Classroom", 70);
        Room room2 = new Room("C106", "Classroom", 70);

        // 3. Create courses
        Course course = new Course(
            "SENG201",
            "Data Structures",
            2,
            instructor,
            3,
            0,
            55,
            "Classroom"
        );

        Course course2 = new Course(
            "SENG202",
            "Software Design",
            3,
            instructor,
            2,
            0,
            40,
            "Classroom"
        );

        // 4. Create sessions
        List<Session> sessions = new ArrayList<>(course.createTheoryAndLabSessions());
        sessions.addAll(course2.createTheoryAndLabSessions());

        List<Room> rooms = List.of(room, room2);

        // 5. Create scheduler
        Scheduler scheduler = new Scheduler(new ConstraintChecker());

        // Generate timetable
        Timetable timetable = scheduler.generateTimetable(sessions, rooms);

        // Print scheduled session count
        System.out.println("Scheduled: " + timetable.getScheduledSessions().size());

        // Print unscheduled session count
        System.out.println("Unscheduled: " + timetable.getUnscheduledSessions().size());

        for (Session session : timetable.getScheduledSessions()) {
            System.out.println(
            session.getSessionId() + " -> " +
            session.getAssignedSlot() + " -> " +
            session.getAssignedRoom().getId()
            );
        }

        if (timetable.getScheduledSessions().size() == 2 && timetable.getUnscheduledSessions().size() == 0) {
            System.out.println("PASS - Session count");
        } else {
            System.out.println("FAIL - Session count");
        }

        Session first = timetable.getScheduledSessions().get(0);
        Session second = timetable.getScheduledSessions().get(1);

        if (!first.getAssignedSlot().overlapsWith(second.getAssignedSlot())) {
            System.out.println("PASS - No time overlap");
        } else {
            System.out.println("FAIL - Time overlap");
        }

    }
}