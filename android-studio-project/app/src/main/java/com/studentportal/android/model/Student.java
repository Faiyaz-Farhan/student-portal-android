package com.studentportal.android.model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Student extends User {
    private String studentNumber;
    private String major;
    private int year;
    private String enrollmentDate;
    private double gpa;

    public Student() {
        super();
        setRole(Role.STUDENT);
        this.enrollmentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public Student(String username, String password, String fullName, String email, String phone,
                   String studentNumber, String major, int year) {
        super(username, password, fullName, email, phone, Role.STUDENT);
        this.studentNumber = studentNumber;
        this.major = major;
        this.year = year;
        this.enrollmentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        this.gpa = 0.0;
    }

    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }

    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public String getEnrollmentDate() { return enrollmentDate; }
    public void setEnrollmentDate(String enrollmentDate) { this.enrollmentDate = enrollmentDate; }

    public double getGpa() { return gpa; }
    public void setGpa(double gpa) { this.gpa = gpa; }

    @Override
    public String toString() {
        return getFullName() + " (" + studentNumber + ")";
    }
}
