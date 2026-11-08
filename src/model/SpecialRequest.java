package model;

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
}
