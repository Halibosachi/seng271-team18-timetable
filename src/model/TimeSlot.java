package model;

public class TimeSlot {
    private String day;
    private int startHour;
    private int duration;

    public TimeSlot(String day, int startHour, int duration) {
        this.day = day;
        this.startHour = startHour;
        this.duration = duration;
    }

    public boolean overlapsWith(TimeSlot other) {
        if (other == null || this.day == null || other.day == null) {
            return false;
        }
        if (!this.day.equalsIgnoreCase(other.day)) {
            return false;
        }
        return this.startHour < other.getEndHour() && other.startHour < this.getEndHour();
    }

    public boolean isWithinWorkingHours() {
        return startHour >= 9 && getEndHour() <= 17 && duration > 0;
    }

    public String getDay() {
        return day;
    }

    public int getStartHour() {
        return startHour;
    }

    public int getEndHour() {
        return startHour + duration;
    }

    public int getDuration() {
        return duration;
    }

    @Override
    public String toString() {
        return day + " " + String.format("%02d:00-%02d:00", startHour, getEndHour());
    }
}
