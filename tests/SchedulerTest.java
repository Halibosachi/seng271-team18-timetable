import model.*;
import java.util.List;
import java.util.ArrayList;

public class SchedulerTest {

    public static void main(String[] args) {

        // 1. Create instructors
        Instructor instructor = new Instructor("INS01", "Ali");
        Instructor instructor2 = new Instructor("INS02", "Mehmet");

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
            instructor2,
            2,
            0,
            40,
            "Classroom"
        );

        // 4. Create sessions
        List<Session> sessions = new ArrayList<>(course.createTheoryAndLabSessions());
        sessions.addAll(course2.createTheoryAndLabSessions());

        List<Room> rooms = List.of(room);

        // 5. Create scheduler
        Scheduler scheduler = new Scheduler(new ConstraintChecker());

        instructor.addPreferredSlot(new TimeSlot("Tuesday", 9, 3));
        instructor2.addPreferredSlot(new TimeSlot("Monday", 12, 2));

        // Generate timetable
        Timetable timetable = scheduler.generateTimetable(sessions, rooms);

        for (String warning : timetable.getSoftWarnings()) {
            System.out.println(warning);
        }

        System.out.println("Soft warning count: "
                + timetable.getSoftWarnings().size());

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

        // TEST 1: Valid modification

        Session target = timetable.getScheduledSessions().get(0); // SENG201-T
        Room originalRoom = target.getAssignedRoom();

        TimeSlot validSlot = new TimeSlot("Tuesday", 9, 3);

        boolean result1 = scheduler.modifyAssignment(
                target, validSlot, originalRoom, timetable);

        System.out.println("Test 1 - Valid modification: " + result1);
        System.out.println("New slot: " + target.getAssignedSlot());

        System.out.println("Warnings after modification: " + timetable.getSoftWarnings().size());


        // TEST 2: Room conflict
        // SENG202-T occupies C105 on Monday 12:00-14:00.
        // Moving SENG201-T to Monday 11:00-14:00 causes overlap.

        TimeSlot conflictingSlot = new TimeSlot("Monday", 11, 3);

        boolean result2 = scheduler.modifyAssignment(
                target, conflictingSlot, originalRoom, timetable);

        System.out.println("Test 2 - Conflict rejected: " + !result2);


        // TEST 3: Previous assignment preserved

        boolean preserved = target.getAssignedSlot() == validSlot;

        System.out.println("Test 3 - Assignment preserved: " + preserved);
        System.out.println("Final slot: " + target.getAssignedSlot());

        // TEST 4: Invalid duration

        TimeSlot invalidSlot = new TimeSlot("Tuesday", 9, 2);

        boolean result4 = scheduler.modifyAssignment(
                target, invalidSlot, originalRoom, timetable);

        boolean test4Passed = !result4
                && target.getAssignedSlot() == validSlot;

        System.out.println("Test 4 - Invalid duration rejected: "
                + test4Passed);

        // TEST 5: Cannot modify an unscheduled session

        boolean removed = timetable.removeAssignment(target);

        boolean result5 = scheduler.modifyAssignment(
                target, validSlot, originalRoom, timetable);

        boolean test5Passed = removed
                && !result5
                && !target.isScheduled()
                && timetable.getUnscheduledSessions().contains(target);

        System.out.println("Test 5 - Unscheduled modification rejected: "
                + test5Passed);

    }
}