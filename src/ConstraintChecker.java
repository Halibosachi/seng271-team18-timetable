import model.*;

public class ConstraintChecker {
    
    public boolean checkAllHardConstraints(Session session, TimeSlot slot, Room room, Timetable timetable) {
        return getTimeProblem(session, slot, timetable) == null
        && getRoomProblem(session, slot, room, timetable) == null;
    }

    // HC-01: Instructor conflict
    public boolean checkInstructorConflict(Session session, TimeSlot slot, Timetable timetable) {
        for(Session existing : timetable.getScheduledSessions()) {
            if (existing == session) {
                continue;
            }

            boolean sameInstructor = session.getCourse().getInstructor().getId().equals(existing.getCourse().getInstructor().getId());
            boolean timeOverlap = existing.getAssignedSlot().overlapsWith(slot);

            if (sameInstructor && timeOverlap) {
                return false;
            }
            
        }
        return true;
    }

    // HC-02: Room conflict
    public boolean checkRoomConflict(Session session, TimeSlot slot, Room room, Timetable timetable) {
        for(Session existing : timetable.getScheduledSessions()) {
            if (existing == session) {
                continue;
            }

            boolean sameRoom = room.getId().equals(existing.getAssignedRoom().getId());
            boolean timeOverlap = existing.getAssignedSlot().overlapsWith(slot);

            if (sameRoom && timeOverlap) {
                return false;
            }
            
        }
        return true;
    }

    // HC-03: Year-group conflict
    public boolean checkYearGroupConflict(Session session, TimeSlot slot, Timetable timetable) {
        for(Session existing : timetable.getScheduledSessions()) {
            if (existing == session) {
                continue;
            }

            boolean sameYear = session.getCourse().getYearGroup() == existing.getCourse().getYearGroup();
            boolean timeOverlap = existing.getAssignedSlot().overlapsWith(slot);

            if (sameYear && timeOverlap) {
                return false;
            }
            
        }
        return true;
    }

    // HC-04: Working hours
    public boolean checkWorkingHours(TimeSlot slot) {
        return  slot.isWithinWorkingHours() && (slot.getDay().equalsIgnoreCase("Monday") 
                                             || slot.getDay().equalsIgnoreCase("Tuesday")
                                             || slot.getDay().equalsIgnoreCase("Wednesday")
                                             || slot.getDay().equalsIgnoreCase("Thursday")
                                             || slot.getDay().equalsIgnoreCase("Friday"));
    }

    // HC-05: Room capacity
    public boolean checkRoomCapacity(Session session, Room room) {
        if (session.getCourse().getStudentCount() > room.getCapacity()) {
            return false;
        }
        return true;
    }

    // HC-06: Room type
    public boolean checkRoomType(Session session, Room room) {
        if ("LAB".equalsIgnoreCase(session.getKind())) {
            return "Laboratory".equalsIgnoreCase(room.getType()) || "LAB".equalsIgnoreCase(room.getType());
        } else if ("THEORY".equalsIgnoreCase(session.getKind())) {
            return "Classroom".equalsIgnoreCase(room.getType()) || "THEORY".equalsIgnoreCase(room.getType());
        } else {
            return false;
        }
    }

    // HC-07: Instructor availability
    public boolean checkInstructorAvailability(Session session, TimeSlot slot) {
        return session.getCourse().getInstructor().isAvailable(slot);
    }

    // HC-08: Fixed-time requirement
    public boolean checkFixedTime(Session session, TimeSlot slot) {
        if (!session.hasFixedTime()) {
            return true;
        }

        return session.getFixedSlot().getDay().equalsIgnoreCase(slot.getDay()) 
            && session.getFixedSlot().getStartHour() == slot.getStartHour() 
            && session.getFixedSlot().getDuration() == slot.getDuration();

    }

    // HC-09: Room availability
    public boolean checkRoomAvailability(Room room, TimeSlot slot) {   
        return room.isAvailable(slot);
    }

    // SC-02 Instructor preference
    public boolean checkInstructorPreference(Session session) {
        return session.getCourse().getInstructor().prefers(session.getAssignedSlot());
    }

    private int dayIndex(String day) {
    String[] days = { "Monday", "Tuesday", "Wednesday","Thursday", "Friday"};

    for (int i = 0; i < days.length; i++) {
        if (days[i].equalsIgnoreCase(day)) {
            return i;
        }
    }

    return -1;
    }


    public boolean checkTheoryBeforeLab(Session theory, Session lab) {

    TimeSlot theorySlot = theory.getAssignedSlot();
    TimeSlot labSlot = lab.getAssignedSlot();

    int theoryDay = dayIndex(theorySlot.getDay());
    int labDay = dayIndex(labSlot.getDay());

    if(theoryDay < labDay) {
        return true;
    } else if(theoryDay == labDay) {
        return theorySlot.getEndHour() <= labSlot.getStartHour();
    }

    return false;

    }

    public boolean checkConsecutiveSessions(Session theory, Session lab) {
    TimeSlot theorySlot = theory.getAssignedSlot();
    TimeSlot labSlot = lab.getAssignedSlot();

    if (!theorySlot.getDay().equalsIgnoreCase(labSlot.getDay())) {
        return false;
    }

    return theorySlot.getEndHour() == labSlot.getStartHour() || labSlot.getEndHour() == theorySlot.getStartHour();
    }

    public int getGapHours(Session first, Session second) {
    TimeSlot firstSlot = first.getAssignedSlot();
    TimeSlot secondSlot = second.getAssignedSlot();

    if (first.getCourse().getYearGroup() != second.getCourse().getYearGroup()) {
        return 0;
    }
    
    if (!firstSlot.getDay().equalsIgnoreCase(secondSlot.getDay())) {
        return 0;
    }
    
    if ((secondSlot.getStartHour() - firstSlot.getEndHour()) > 0) {
        return secondSlot.getStartHour() - firstSlot.getEndHour();
    } else {
        return 0;
    }

    }

    public String getTimeProblem(Session session, TimeSlot slot, Timetable timetable) {
    
    if (slot == null || slot.getDuration() != session.getDurationHours()) {
    return "Invalid session duration.";
    }

    if (!checkWorkingHours(slot)) {
        return "HC-04: Outside working hours.";
    }

    // HC-08 Fixed time
    if (!checkFixedTime(session, slot)) {
        return "HC-08: not in fixed-slot";
    }
    
    // HC-07 Instructor availability
    if (!checkInstructorAvailability(session, slot)) {
        return "HC-07 not in instructor's working hours";
    }

    // HC-01 Instructor conflict
    if (!checkInstructorConflict(session, slot, timetable)) {
        return "HC-01 Instructor has overlapping courses";
    }

    // HC-03 Year group conflict
    if (!checkYearGroupConflict(session, slot, timetable)) {
        return "HC-03 year group has overlapping courses";
    }

    return null;
    }

    public String getRoomProblem(Session session, TimeSlot slot,
                             Room room, Timetable timetable) {

    // HC-06 Room type
    if (!checkRoomType(session, room)) {
        return "HC-06: Incorrect room type.";
    }

    // HC-05 Room capacity
    if (!checkRoomCapacity(session, room)) {
        return "HC-05: Insufficient room capacity.";
    }

    // HC-09 Room availability
    if (!checkRoomAvailability(room, slot)) {
        return "HC-09 Unavailable room.";
    }


    // HC-02 Room conflict
    if (!checkRoomConflict(session, slot, room, timetable)) {
        return "HC-02 room conflict";
    }

    return null;
    }
    
}
