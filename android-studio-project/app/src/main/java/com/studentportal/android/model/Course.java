package com.studentportal.android.model;

import java.util.UUID;

public class Course {
    private String id;
    private String code;
    private String name;
    private String description;
    private int credits;
    private String teacherId;
    private String semester;
    private int capacity;
    private boolean active;

    public Course() {
        this.id = UUID.randomUUID().toString();
        this.active = true;
    }

    public Course(String code, String name, String description, int credits, String teacherId, String semester, int capacity) {
        this();
        this.code = code;
        this.name = name;
        this.description = description;
        this.credits = credits;
        this.teacherId = teacherId;
        this.semester = semester;
        this.capacity = capacity;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
