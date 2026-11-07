import model.*;

public class ConstraintChecker {
    
    public boolean checkAllHardConstraints(Session session, TimeSlot slot, Room room, Timetable timetable) {
        // TODO: Implement in Code v3
        return true;
    }

    // HC-01: Instructor conflict
    public boolean checkInstructorConflict(Session session, TimeSlot slot, Timetable timetable) {
        // TODO: Implement in Code v3
        return true;
    }

    // HC-02: Room conflict
    public boolean checkRoomConflict(Session session, TimeSlot slot, Room room, Timetable timetable) {
        // TODO: Implement in Code v3
        return true;
    }

    // HC-03: Year-group conflict
    public boolean checkYearGroupConflict(Session session, TimeSlot slot, Timetable timetable) {
        // TODO: Implement in Code v3
        return true;
    }

    // HC-04: Working hours
    public boolean checkWorkingHours(TimeSlot slot) {
        // TODO: Implement in Code v3
        return true;
    }

    // HC-05: Room capacity
    public boolean checkRoomCapacity(Session session, Room room) {
        // TODO: Implement in Code v3
        return true;
    }

    // HC-06: Room type
    public boolean checkRoomType(Session session, Room room) {
        // TODO: Implement in Code v3
        return true;
    }

    // HC-07: Instructor availability
    public boolean checkInstructorAvailability(Session session, TimeSlot slot) {
        // TODO: Implement in Code v3
        return true;
    }

    // HC-08: Fixed-time requirement
    public boolean checkFixedTime(Session session, TimeSlot slot) {
        // TODO: Implement in Code v3
        return true;
    }

    // HC-09: Room availability
    public boolean checkRoomAvailability(Room room, TimeSlot slot) {
        // TODO: Implement in Code v3
        return true;
    }
    
}
