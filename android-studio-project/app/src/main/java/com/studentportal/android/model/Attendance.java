package com.studentportal.android.model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class Attendance {
    private String id;
    private String studentId;
    private String courseId;
    private String date;
    private AttendanceStatus status;
    private String note;

    public Attendance() {
        this.id = UUID.randomUUID().toString();
        this.date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        this.status = AttendanceStatus.PRESENT;
    }

    public Attendance(String studentId, String courseId, String date, AttendanceStatus status) {
        this();
        this.studentId = studentId;
        this.courseId = courseId;
        this.date = date;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
