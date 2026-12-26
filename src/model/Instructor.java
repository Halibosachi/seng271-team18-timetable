package model;

import java.util.ArrayList;
import java.util.List;

public class Instructor {
    private String id;
    private String name;
    private List<TimeSlot> unavailableSlots;
    private List<TimeSlot> preferredSlots;

    public Instructor(String id, String name) {
        this.id = id;
        this.name = name;
        this.unavailableSlots = new ArrayList<>();
        this.preferredSlots = new ArrayList<>();
    }

    public Instructor(String id, String name, List<TimeSlot> unavailableSlots, List<TimeSlot> preferredSlots) {
        this.id = id;
        this.name = name;
        this.unavailableSlots = unavailableSlots != null ? unavailableSlots : new ArrayList<>();
        this.preferredSlots = preferredSlots != null ? preferredSlots : new ArrayList<>();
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

    public boolean prefers(TimeSlot slot) {
        if (slot == null || preferredSlots.isEmpty()) {
            return true;
        }
        for (TimeSlot preferred : preferredSlots) {

            if (preferred.getDay().equalsIgnoreCase(slot.getDay())
                && slot.getStartHour() >= preferred.getStartHour()
                && slot.getEndHour() <= preferred.getEndHour()) {
                return true;
            }

        }
        return false;
    }

    public void addUnavailableSlot(TimeSlot slot) {
        if (slot != null) {
            unavailableSlots.add(slot);
        }
    }

    public void addPreferredSlot(TimeSlot slot) {
        if (slot != null) {
            preferredSlots.add(slot);
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<TimeSlot> getUnavailableSlots() {
        return unavailableSlots;
    }

    public List<TimeSlot> getPreferredSlots() {
        return preferredSlots;
    }
}
