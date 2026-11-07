import model.*;
import java.util.List;

public class Scheduler {
    private ConstraintChecker constraintChecker;

    public Scheduler(ConstraintChecker constraintChecker) {
        this.constraintChecker = constraintChecker;
    }

    public Timetable generateTimetable(List<Session> sessions, List<Room> rooms) {
        // TODO: Implement scheduling in Code v3
        return new Timetable();
    }

    public boolean tryAssignSession(Session session, List<Room> rooms, Timetable timetable) {
        // TODO: Implement candidate search in Code v3
        return false;
    }
}
