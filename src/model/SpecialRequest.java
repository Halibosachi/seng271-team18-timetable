package model;

import java.util.ArrayList;
import java.util.List;

public class SpecialRequest {
    private String courseCode;
    private String requestType;
    private boolean mandatory;
    private TimeSlot targetSlot;
    private String targetRoomId;

    public SpecialRequest(String courseCode, String requestType, boolean mandatory,
                          TimeSlot targetSlot, String targetRoomId) {
        this.courseCode = courseCode;
        this.requestType = requestType;
        this.mandatory = mandatory;
        this.targetSlot = targetSlot;
        this.targetRoomId = targetRoomId;
    }

    public boolean applyToSession(Session session) {
        if (session == null || requestType == null) {
            return false;
        }

        if ("FIXED_TIME".equalsIgnoreCase(requestType)) {
            if (targetSlot == null) {
                return false;
            }
            int duration = targetSlot.getDuration() > 0
                    ? targetSlot.getDuration()
                    : session.getDurationHours();
            TimeSlot resolvedSlot = new TimeSlot(targetSlot.getDay(), targetSlot.getStartHour(), duration);

            TimeSlot existing = session.getFixedSlot();

            if (existing != null) {
                boolean sameTime = existing.getDay().equalsIgnoreCase(resolvedSlot.getDay())
                                && existing.getStartHour() == resolvedSlot.getStartHour()
                                && existing.getDuration() == resolvedSlot.getDuration();

                if (!sameTime) {
                    session.setRequestConflict("Conflicting FIXED_TIME requests: " + existing + " and " + resolvedSlot);
                }    

                return sameTime;
            }

            session.setFixedSlot(resolvedSlot);
            return true;
        }

        if ("SPECIFIC_ROOM".equalsIgnoreCase(requestType)) {
            if (targetRoomId == null || targetRoomId.isEmpty()) {
                return false;
            }

            if (session.hasSpecificRoom()) {
                String existing = session.getRequiredRoomId();
                boolean sameRoom = existing.equalsIgnoreCase(targetRoomId);

                if (!sameRoom) {
                    session.setRequestConflict("Conflicting SPECIFIC_ROOM requests: " + existing + " and " + targetRoomId);
                }
                return sameRoom;
            }

            session.setRequiredRoomId(targetRoomId);
            return true;
        }

        if ("LAB_BEFORE_THEORY".equalsIgnoreCase(requestType)) {
            session.getCourse().setLabBeforeTheoryAllowed(true);
            return true;
        }

        return false;
    }

    public boolean applyToSessions(List<Session> sessions, List<Room> rooms) {
        if (sessions == null || courseCode == null || requestType == null) {
            return false;
        }

        // 1. Check if courseCode targets a specific session ID (e.g., SENG271-T or SENG301-L)
        for (Session session : sessions) {
            if (session.getSessionId() != null && session.getSessionId().equalsIgnoreCase(courseCode)) {
                return applyToSession(session);
            }
        }

        // 2. Otherwise collect all sessions belonging to the course
        List<Session> courseSessions = new ArrayList<>();
        for (Session session : sessions) {
            if (session.getCourse() != null
                    && session.getCourse().getCode() != null
                    && session.getCourse().getCode().equalsIgnoreCase(courseCode)) {
                courseSessions.add(session);
            }
        }

        if (courseSessions.isEmpty()) {
            return false;
        }

        if("LAB_BEFORE_THEORY".equalsIgnoreCase(requestType)) {
            return applyToSession(courseSessions.get(0));
        }

        if ("FIXED_TIME".equalsIgnoreCase(requestType)) {
            // Apply course-level fixed time to the THEORY session first (or first session if no theory exists)
            for (Session session : courseSessions) {
                if ("THEORY".equalsIgnoreCase(session.getKind())) {
                    return applyToSession(session);
                }
            }
            return applyToSession(courseSessions.get(0));
        }

        if ("SPECIFIC_ROOM".equalsIgnoreCase(requestType)) {
            Room targetRoom = findRoomById(rooms, targetRoomId);
            if (targetRoom != null) {
                boolean isLabRoom = "Laboratory".equalsIgnoreCase(targetRoom.getType())
                        || "LAB".equalsIgnoreCase(targetRoom.getType());
                String desiredKind = isLabRoom ? "LAB" : "THEORY";
                for (Session session : courseSessions) {
                    if (desiredKind.equalsIgnoreCase(session.getKind())) {
                        return applyToSession(session);
                    }
                }
            }

            boolean applied = false;
            for (Session session : courseSessions) {
                if (applyToSession(session)) {
                    applied = true;
                }
            }
            return applied;
        }

        return false;
    }

    private Room findRoomById(List<Room> rooms, String roomId) {
        if (rooms == null || roomId == null) {
            return null;
        }
        for (Room room : rooms) {
            if (room.getId() != null && room.getId().equalsIgnoreCase(roomId)) {
                return room;
            }
        }
        return null;
    }

    public boolean isMandatory() {
        return mandatory;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getRequestType() {
        return requestType;
    }

    public TimeSlot getTargetSlot() {
        return targetSlot;
    }

    public String getTargetRoomId() {
        return targetRoomId;
    }

    @Override
    public String toString() {
        if ("FIXED_TIME".equalsIgnoreCase(requestType) && targetSlot != null) {
            return requestType + " -> " + courseCode + " at " + targetSlot.getDay()
                    + " " + String.format("%02d:00", targetSlot.getStartHour());
        }
        if ("SPECIFIC_ROOM".equalsIgnoreCase(requestType) && targetRoomId != null) {
            return requestType + " -> " + courseCode + " in room " + targetRoomId;
        }
        return requestType + " -> " + courseCode;
    }
}
