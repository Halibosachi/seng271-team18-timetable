import model.*;
import java.util.List;
import java.util.ArrayList;

public class Scheduler {
    private ConstraintChecker constraintChecker;

    public Scheduler(ConstraintChecker constraintChecker) {
        this.constraintChecker = constraintChecker;
    }

    public Timetable generateTimetable(List<Session> sessions, List<Room> rooms) {
        
        Timetable timetable = new Timetable();

        List<Session> orderSessions = new ArrayList<>();

        for(Session session : sessions) {
            if(session.hasFixedTime()) {
                orderSessions.add(session);
            }
        }

        for(Session session : sessions) {
            if(!session.hasFixedTime()) {
                orderSessions.add(session);
            }
        }

        for(Session session : orderSessions) {
            if(!tryAssignSession(session, rooms, timetable)) {
                session.setUnscheduledInfo("No valid assignment found", "UNSCHEDULED");
                timetable.addUnscheduledSession(session);
            }
        }

        updateSoftWarnings(timetable);

        return timetable;

    }

    public boolean tryAssignSession(Session session, List<Room> rooms, Timetable timetable) {
        
        List<TimeSlot> candidateSlots = new ArrayList<>();

        if(session.hasFixedTime()) {
            candidateSlots.add(session.getFixedSlot());
        } else {
            String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
            for(String day : days) {
                for(int hour = 9; hour <= 17 - session.getDurationHours(); hour++) {
                    TimeSlot timeSlot = new TimeSlot(day, hour, session.getDurationHours());
                    candidateSlots.add(timeSlot);
                }
            }
        }
        
        for(TimeSlot slot : candidateSlots) {
            for(Room room : rooms) {

                if(session.hasSpecificRoom() && !session.getRequiredRoomId().equals(room.getId())) {
                    continue;
                }

                if(constraintChecker.checkAllHardConstraints(session, slot, room, timetable)) {
                    session.assign(slot, room);
                    timetable.addScheduledSession(session);
                    return true;
                }
            }
        }
        
        return false;

    }

    public boolean modifyAssignment(Session session, TimeSlot newSlot, Room newRoom, Timetable timetable) {
        if(!timetable.getScheduledSessions().contains(session)) {
            return false;
        }

        if(newSlot == null || newRoom == null) {
            return false;
        }

        if(session.hasSpecificRoom() && !session.getRequiredRoomId().equals(newRoom.getId())) {
            return false;
        }

        if(newSlot.getDuration() != session.getDurationHours()) {
            return false;
        }

        if(!constraintChecker.checkAllHardConstraints(session, newSlot, newRoom, timetable)) {
            return false;
        }

        session.assign(newSlot, newRoom);
        updateSoftWarnings(timetable);
        return true;

    }

    public void updateSoftWarnings(Timetable timetable) {
        timetable.getSoftWarnings().clear();

        for(Session session : timetable.getScheduledSessions()) {
            if(!constraintChecker.checkInstructorPreference(session)) {
                timetable.addSoftWarning("SC-02 " + session.getSessionId() + " is outside instructor's preferred hours.");
            }

            if(session.getKind().equals("THEORY") && !session.getCourse().isLabBeforeTheoryAllowed()) {
                for(Session other : session.getCourse().getSessions()) {
                    if(other.getKind().equals("LAB") && other.isScheduled()) {
                        if(!constraintChecker.checkTheoryBeforeLab(session, other)) {
                            timetable.addSoftWarning("SC-01 " + session.getSessionId() + " is scheduled after its laboratory session. ");
                        }
                    }
                }
            }

        }
    }


}
