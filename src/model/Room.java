package model;

import java.util.ArrayList;
import java.util.List;

public class Room {
    private String id;
    private String type;
    private int capacity;
    private List<TimeSlot> unavailableSlots;

    public Room(String id, String type, int capacity) {
        this.id = id;
        this.type = type;
        this.capacity = capacity;
        this.unavailableSlots = new ArrayList<>();
    }

    public Room(String id, String type, int capacity, List<TimeSlot> unavailableSlots) {
        this.id = id;
        this.type = type;
        this.capacity = capacity;
        this.unavailableSlots = unavailableSlots != null ? unavailableSlots : new ArrayList<>();
    }

    public boolean isSuitableFor(Session s) {
        if (s == null || s.getCourse() == null) {
            return false;
        }
        if (this.capacity < s.getCourse().getStudentCount()) {
            return false;
        }
        String kind = s.getKind();
        if ("LAB".equalsIgnoreCase(kind)) {
            return "Laboratory".equalsIgnoreCase(this.type) || "LAB".equalsIgnoreCase(this.type);
        }
        return "Classroom".equalsIgnoreCase(this.type) || "THEORY".equalsIgnoreCase(this.type);
    }

    public boolean isAvailable(TimeSlot slot) {
        if (slot == null) {
            return false;
        }
        for (TimeSlot unavailable : unavailableSlots) {
            if (unavailable.overlapsWith(slot)) {
                return false;
            }
        }
        return true;
    }

    public void addUnavailableSlot(TimeSlot slot) {
        if (slot != null) {
            unavailableSlots.add(slot);
        }
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    public List<TimeSlot> getUnavailableSlots() {
        return unavailableSlots;
    }
}
