import model.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;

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
                session.unassign();
                timetable.addUnscheduledSession(session);
            }
        }

        updateSoftWarnings(timetable);

        return timetable;

    }

    public boolean tryAssignSession(Session session, List<Room> rooms, Timetable timetable) {

        if (session.getRequestConflict() != null) {
            session.setUnscheduledInfo(session.getRequestConflict(), "CONSTRAINT");
            return false;
        }
        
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
        
        String timeProblem = "No valid time slot found.";
        String roomProblem = "No suitable room found.";
        boolean validTimeFound = false;
        int bestPriority = 0;

        for(TimeSlot slot : candidateSlots) {

            timeProblem = constraintChecker.getTimeProblem(session, slot, timetable);
            
            if(timeProblem != null) {
            continue;
            }

            validTimeFound = true;

            for(Room room : rooms) {

            if(session.hasSpecificRoom() &&
            !session.getRequiredRoomId().equals(room.getId())) {
                continue;
            }

            String problem = constraintChecker.getRoomProblem(session, slot, room, timetable);

            if(problem == null) {
                session.assign(slot, room);
                timetable.addScheduledSession(session);
                return true;
            }

            int priority = 1;

            if (constraintChecker.checkRoomType(session, room)) {
                if (constraintChecker.checkRoomCapacity(session, room)) {
                    priority = 3;
                } else {
                    priority = 2;
                }
            }

            if (priority > bestPriority) {
                bestPriority = priority;
                roomProblem = problem;
            }

        }

        }
        
            if (!validTimeFound) {
            session.setUnscheduledInfo(timeProblem, "CONSTRAINT");
            } 
            else if (session.hasSpecificRoom()) {
                session.setUnscheduledInfo(
                    "Required room " + session.getRequiredRoomId()
                    + ": " + roomProblem, "CONSTRAINT");
            } 
            else {
                session.setUnscheduledInfo(roomProblem, "NO ROOM");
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

            if(session.getKind().equals("THEORY")) {
                for(Session other : session.getCourse().getSessions()) {
                    if(other.getKind().equals("LAB") && other.isScheduled()) {
                       
                        if(!session.getCourse().isLabBeforeTheoryAllowed() &&
                           !constraintChecker.checkTheoryBeforeLab(session, other) ) {
                            timetable.addSoftWarning("SC-01 " + session.getSessionId() + " is scheduled after its laboratory session. ");
                           }

                           if(!constraintChecker.checkConsecutiveSessions(session, other)) {
                            timetable.addSoftWarning("SC-04 " + session.getSessionId() + " and " + other.getSessionId() + " are not consecutive.");
                           }


                    }
                }
            }

        }

        addGapWarnings(timetable);
    }

    private void addGapWarnings(Timetable timetable) {

    List<Session> sorted = new ArrayList<>(timetable.getScheduledSessions());

    sorted.sort(Comparator
            .comparingInt((Session s) -> s.getCourse().getYearGroup())
            .thenComparing(s -> s.getAssignedSlot().getDay(),
                    String.CASE_INSENSITIVE_ORDER)
            .thenComparingInt(s -> s.getAssignedSlot().getStartHour()));

        for (int i = 0; i < sorted.size() - 1; i++) {
            Session first = sorted.get(i);
            Session second = sorted.get(i+1);

            int gap = constraintChecker.getGapHours(first, second);

            boolean lastOfDay = i + 2 >= sorted.size() 
                    || sorted.get(i + 2).getCourse().getYearGroup()
                    != second.getCourse().getYearGroup()
                    || !sorted.get(i + 2).getAssignedSlot().getDay()
                    .equalsIgnoreCase(second.getAssignedSlot().getDay());

            if (gap > 0 && lastOfDay && canMoveEarlier(second, gap, timetable)) {
                timetable.addSoftWarning("SC-03 Year " + first.getCourse().getYearGroup()+ " has a " + gap + "-hour gap on "+ first.getAssignedSlot().getDay());
            }
        }
    }

    private boolean canMoveEarlier(Session session, int gap, Timetable timetable) {

    if (session.hasFixedTime()) {
        return false;
    }

    TimeSlot currentSlot = session.getAssignedSlot();

    TimeSlot timeSlot = new TimeSlot(currentSlot.getDay(), currentSlot.getStartHour() - gap, session.getDurationHours());

    return constraintChecker.checkAllHardConstraints(session, timeSlot, session.getAssignedRoom(), timetable);

    }

    public boolean removeAssignment(Session session, Timetable timetable) {

        if(!timetable.removeAssignment(session)) {
            return false;
        } else {
            updateSoftWarnings(timetable);
            return true;
        }   
        
    }




}
