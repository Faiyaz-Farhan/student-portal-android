package com.studentportal.android.model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class Enrollment {
    private String id;
    private String studentId;
    private String courseId;
    private String enrolledDate;
    private String status;

    public Enrollment() {
        this.id = UUID.randomUUID().toString();
        this.enrolledDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        this.status = "ACTIVE";
    }

    public Enrollment(String studentId, String courseId) {
        this();
        this.studentId = studentId;
        this.courseId = courseId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getEnrolledDate() { return enrolledDate; }
    public void setEnrolledDate(String enrolledDate) { this.enrolledDate = enrolledDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
