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
    private String requestConflict;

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
        unscheduledReason = null;
        problemType = null;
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

    public String getSessionId(){
        return sessionId;
    }

    public Course getCourse(){
        return course;
    }

    public String getKind(){
        return kind;
    }

    public TimeSlot getAssignedSlot(){
        return assignedSlot;
    }

    public int getDurationHours(){
        return durationHours;
    }

    public Room getAssignedRoom(){
        return assignedRoom;
    }

    public TimeSlot getFixedSlot(){
        return fixedSlot;
    }

    public String getRequiredRoomId(){
        return requiredRoomId;
    }

    public String getUnscheduledReason(){
        return unscheduledReason;
    }

    public String getProblemType(){
        return problemType;
    }

    public String getRequestConflict() {
        return requestConflict;
    }

    public void setFixedSlot(TimeSlot slot) {
        fixedSlot = slot;
    }

    public void setRequiredRoomId(String roomId) {
        requiredRoomId = roomId;
    }

    public void setRequestConflict(String reason) {
        requestConflict = reason;
    }
}
