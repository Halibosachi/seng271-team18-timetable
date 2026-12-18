import model.*;

public class ConstraintChecker {
    
    public boolean checkAllHardConstraints(Session session, TimeSlot slot, Room room, Timetable timetable) {
        return checkInstructorConflict(session, slot,  timetable) 
            && checkRoomConflict(session, slot, room, timetable)
            && checkYearGroupConflict(session, slot, timetable)
            && checkWorkingHours(slot)
            && checkRoomCapacity(session, room)
            && checkRoomType(session, room)
            && checkInstructorAvailability(session, slot)
            && checkFixedTime(session, slot)
            && checkRoomAvailability(room, slot);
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

    // SC-02 Instructur preference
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
    
}
