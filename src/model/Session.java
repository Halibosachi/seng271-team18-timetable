package model;

public class Session {
    private String sessionId;
    private Course course;
    private String kind;
    private int durationHours;
    private TimeSlot assignedSlot;
    private Room assignedRoom;
    private TimeSlot fixedSlot;
    private String requiredRoomId;
    private String unscheduledReason;
    private String problemType;

    public Session(String sessionId, Course course, String kind, int durationHours) {
        this.sessionId = sessionId;
        this.course = course;
        this.kind = kind;
        this.durationHours = durationHours;
    }

    public boolean isScheduled() {
        return assignedSlot != null && assignedRoom != null;
    }

    public void assign(TimeSlot slot, Room room) {
        assignedSlot = slot;
        assignedRoom = room;
    }

    public void unassign() {
        assignedSlot = null;
        assignedRoom = null;
    }

    public boolean hasFixedTime() {
        return  fixedSlot != null;
    }

    public boolean hasSpecificRoom() {
        return  requiredRoomId != null && !requiredRoomId.isEmpty();
    }

    public void setUnscheduledInfo(String reason, String type){
        unscheduledReason = reason;
        problemType = type;
    }
}
