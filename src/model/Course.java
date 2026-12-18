package model;

import java.util.ArrayList;
import java.util.List;

public class Course {
    private String code;
    private String title;
    private int yearGroup;
    private Instructor instructor;
    private int theoryHours;
    private int labHours;
    private int studentCount;
    private String requiredRoomType;
    private List<Session> sessions;
    private boolean labBeforeTheoryAllowed = false;

    public Course(String code, String title, int yearGroup, Instructor instructor,
                  int theoryHours, int labHours, int studentCount, String requiredRoomType) {
        this.code = code;
        this.title = title;
        this.yearGroup = yearGroup;
        this.instructor = instructor;
        this.theoryHours = theoryHours;
        this.labHours = labHours;
        this.studentCount = studentCount;
        this.requiredRoomType = requiredRoomType;
        this.sessions = new ArrayList<>();
    }

    public Course(String code, String title, int yearGroup, Instructor instructor,
                  int theoryHours, int labHours, int studentCount) {
        this(code, title, yearGroup, instructor, theoryHours, labHours, studentCount,
             labHours > 0 ? "Laboratory" : "Classroom");
    }

    public List<Session> createTheoryAndLabSessions() {
        sessions.clear();
        if (theoryHours > 0) {
            sessions.add(new Session(code + "-T", this, "THEORY", theoryHours));
        }
        if (labHours > 0) {
            sessions.add(new Session(code + "-L", this, "LAB", labHours));
        }
        return sessions;
    }

    public List<Session> getSessions() {
        return sessions;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public int getYearGroup() {
        return yearGroup;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public int getTheoryHours() {
        return theoryHours;
    }

    public int getLabHours() {
        return labHours;
    }

    public String getRequiredRoomType() {
        return requiredRoomType;
    }

    public boolean isLabBeforeTheoryAllowed() {
        return labBeforeTheoryAllowed;
    }

    public void setLabBeforeTheoryAllowed(boolean allowed) {
        this.labBeforeTheoryAllowed = allowed;
    }
}
