package model;

import java.util.List;
import java.util.ArrayList;

public class Timetable {
    private List<Session> scheduledSessions;
    private List<Session> unscheduledSessions;
    private List<String> softWarnings;

    public Timetable() {
        scheduledSessions = new ArrayList<>();
        unscheduledSessions = new ArrayList<>();
        softWarnings = new ArrayList<>();
    }

    public void addScheduledSession(Session session) {
        unscheduledSessions.remove(session);

        if(!scheduledSessions.contains(session)) {
            scheduledSessions.add(session);
        }
        
    }

    public void addUnscheduledSession(Session session) {
        unscheduledSessions.add(session);
    }

    public void addSoftWarning(String warning) {
        softWarnings.add(warning);
    }

    public List<Session> getScheduledSessions() {
        return  scheduledSessions;
    }

    public List<Session> getUnscheduledSessions() {
        return  unscheduledSessions;
    }

    public List<String> getSoftWarnings() {
        return  softWarnings;
    }

    public boolean removeAssignment(Session session) {
        if(!scheduledSessions.contains(session)) {
            return false;
        } 

        session.unassign();
        scheduledSessions.remove(session);
        session.setUnscheduledInfo("Removed manually", "MANUAL_REMOVAL");
        addUnscheduledSession(session);
        return true;
        
    }
    
    
}
