import model.*;
import java.util.List;
import java.util.ArrayList;

public class SchedulerDemo {

    public static void main(String[] args) {

        ConstraintChecker checker = new ConstraintChecker();
        Scheduler scheduler = new Scheduler(checker);

        // Create instructors
        Instructor instructor1 = new Instructor("INS01", "Ali");
        Instructor instructor2 = new Instructor("INS02", "Mehmet");
        Instructor instructor3 = new Instructor("INS03", "Ayse");

        // Create classrooms
        Room room1 = new Room("C101", "Classroom", 60);
        Room room2 = new Room("C102", "Classroom", 40);
        Room room3 = new Room("LAB01", "Laboratory", 35);

        List<Room> rooms = List.of(room1, room2, room3);

        Course course1 = new Course("SENG201", "Data Structures", 2, instructor1, 3, 2, 30, "Classroom");
        Course course2 = new Course("MATH223", "Probability and Statistics", 2, instructor2, 2, 0, 45, "Classroom");
        Course course3 = new Course("SENG301", "Operating Systems", 3, instructor3, 0, 2, 50, "Laboratory");
        
        List<Session> sessions = new ArrayList<>(course1.createTheoryAndLabSessions());
        sessions.addAll(course2.createTheoryAndLabSessions());
        sessions.addAll(course3.createTheoryAndLabSessions());
        
        TimeSlot fixedSlot = new TimeSlot("Wednesday", 13, 2);
        sessions.get(2).setFixedSlot(fixedSlot);

        Timetable timetable = scheduler.generateTimetable(sessions, rooms);

        System.out.println("Scheduled " + timetable.getScheduledSessions().size());
        System.out.println("Unscheduled: " + timetable.getUnscheduledSessions().size());

        for (Session session : timetable.getScheduledSessions()) {
            System.out.println(session.getSessionId() + " -> " + session.getAssignedSlot() + " -> " + session.getAssignedRoom().getId());
        }

        for (Session session : timetable.getUnscheduledSessions()) {
            System.out.println(session.getSessionId() + " -> Unscheduled");
        }

        

    }
}