package com.studentportal.android.model;

public class Teacher extends User {
    private String teacherNumber;
    private String department;
    private String title;

    public Teacher() {
        super();
        setRole(Role.TEACHER);
    }

    public Teacher(String username, String password, String fullName, String email, String phone,
                   String teacherNumber, String department, String title) {
        super(username, password, fullName, email, phone, Role.TEACHER);
        this.teacherNumber = teacherNumber;
        this.department = department;
        this.title = title;
    }

    public String getTeacherNumber() { return teacherNumber; }
    public void setTeacherNumber(String teacherNumber) { this.teacherNumber = teacherNumber; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    @Override
    public String toString() {
        return title + " " + getFullName() + " (" + teacherNumber + ")";
    }
}
