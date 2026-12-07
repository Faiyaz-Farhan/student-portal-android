package com.studentportal.android.model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class Grade {
    private String id;
    private String studentId;
    private String courseId;
    private String enrollmentId;
    private double score;
    private String letterGrade;
    private String remarks;
    private String gradedDate;
    private String gradedBy;

    public Grade() {
        this.id = UUID.randomUUID().toString();
        this.gradedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public Grade(String studentId, String courseId, String enrollmentId, double score, String gradedBy) {
        this();
        this.studentId = studentId;
        this.courseId = courseId;
        this.enrollmentId = enrollmentId;
        this.score = score;
        this.gradedBy = gradedBy;
        this.letterGrade = computeLetter(score);
    }

    public static String computeLetter(double score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }

    public static double letterToPoints(String letter) {
        if (letter == null) return 0.0;
        switch (letter) {
            case "A": return 4.0;
            case "B": return 3.0;
            case "C": return 2.0;
            case "D": return 1.0;
            default: return 0.0;
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getEnrollmentId() { return enrollmentId; }
    public void setEnrollmentId(String enrollmentId) { this.enrollmentId = enrollmentId; }

    public double getScore() { return score; }
    public void setScore(double score) {
        this.score = score;
        this.letterGrade = computeLetter(score);
    }

    public String getLetterGrade() { return letterGrade; }
    public void setLetterGrade(String letterGrade) { this.letterGrade = letterGrade; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getGradedDate() { return gradedDate; }
    public void setGradedDate(String gradedDate) { this.gradedDate = gradedDate; }

    public String getGradedBy() { return gradedBy; }
    public void setGradedBy(String gradedBy) { this.gradedBy = gradedBy; }
}
