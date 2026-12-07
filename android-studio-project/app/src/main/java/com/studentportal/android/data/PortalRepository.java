package com.studentportal.android.data;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.studentportal.android.model.Admin;
import com.studentportal.android.model.Attendance;
import com.studentportal.android.model.AttendanceStatus;
import com.studentportal.android.model.Course;
import com.studentportal.android.model.Enrollment;
import com.studentportal.android.model.Grade;
import com.studentportal.android.model.Notice;
import com.studentportal.android.model.NoticePriority;
import com.studentportal.android.model.Role;
import com.studentportal.android.model.Student;
import com.studentportal.android.model.Teacher;
import com.studentportal.android.model.User;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PortalRepository {
    private static final String FILE_NAME = "portal_data.json";
    private static PortalRepository instance;

    private final Context appContext;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private PortalData data;
    private User currentUser;

    public static class PortalData {
        public List<Admin> admins = new ArrayList<>();
        public List<Teacher> teachers = new ArrayList<>();
        public List<Student> students = new ArrayList<>();
        public List<Course> courses = new ArrayList<>();
        public List<Enrollment> enrollments = new ArrayList<>();
        public List<Grade> grades = new ArrayList<>();
        public List<Attendance> attendance = new ArrayList<>();
        public List<Notice> notices = new ArrayList<>();
    }

    private PortalRepository(Context context) {
        this.appContext = context.getApplicationContext();
        load();
    }

    public static synchronized PortalRepository getInstance(Context context) {
        if (instance == null) {
            instance = new PortalRepository(context);
        }
        return instance;
    }

    private void load() {
        File file = new File(appContext.getFilesDir(), FILE_NAME);
        if (file.exists()) {
            try (FileReader reader = new FileReader(file)) {
                PortalData loaded = gson.fromJson(reader, PortalData.class);
                if (loaded != null && loaded.admins != null) {
                    this.data = loaded;
                    return;
                }
            } catch (Exception ignored) {
            }
        }
        this.data = new PortalData();
        seedDefaults();
    }

    public synchronized void save() {
        File file = new File(appContext.getFilesDir(), FILE_NAME);
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        } catch (Exception ignored) {
        }
    }

    private void seedDefaults() {
        Admin admin = new Admin("admin", "admin123", "System Administrator", "admin@portal.edu", "0000000000");
        data.admins.add(admin);

        Teacher t1 = new Teacher("teacher1", "pass123", "Dr. Alice Johnson", "alice@portal.edu", "1111111111",
                "T001", "Computer Science", "Professor");
        Teacher t2 = new Teacher("teacher2", "pass123", "Mr. Bob Smith", "bob@portal.edu", "2222222222",
                "T002", "Mathematics", "Lecturer");
        data.teachers.add(t1);
        data.teachers.add(t2);

        Student s1 = new Student("student1", "pass123", "John Doe", "john@portal.edu", "3333333333",
                "S001", "Computer Science", 2);
        Student s2 = new Student("student2", "pass123", "Jane Roe", "jane@portal.edu", "4444444444",
                "S002", "Mathematics", 1);
        Student s3 = new Student("student3", "pass123", "Mark Lee", "mark@portal.edu", "5555555555",
                "S003", "Computer Science", 3);
        data.students.add(s1);
        data.students.add(s2);
        data.students.add(s3);

        Course c1 = new Course("CS101", "Intro to Programming", "Basics of programming", 3, t1.getId(), "Fall 2026", 30);
        Course c2 = new Course("CS201", "Data Structures", "DS and algorithms", 4, t1.getId(), "Fall 2026", 25);
        Course c3 = new Course("MATH101", "Calculus I", "Differential calculus", 4, t2.getId(), "Fall 2026", 40);
        data.courses.add(c1);
        data.courses.add(c2);
        data.courses.add(c3);

        Enrollment e1 = new Enrollment(s1.getId(), c1.getId());
        Enrollment e2 = new Enrollment(s1.getId(), c2.getId());
        Enrollment e3 = new Enrollment(s2.getId(), c1.getId());
        Enrollment e4 = new Enrollment(s2.getId(), c3.getId());
        Enrollment e5 = new Enrollment(s3.getId(), c2.getId());
        Enrollment e6 = new Enrollment(s3.getId(), c3.getId());
        Collections.addAll(data.enrollments, e1, e2, e3, e4, e5, e6);

        data.grades.add(new Grade(s1.getId(), c1.getId(), e1.getId(), 88.5, t1.getId()));
        data.grades.add(new Grade(s2.getId(), c1.getId(), e3.getId(), 92.0, t1.getId()));
        data.grades.add(new Grade(s3.getId(), c2.getId(), e5.getId(), 76.0, t1.getId()));

        String yesterday = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(System.currentTimeMillis() - 86400000L));
        data.attendance.add(new Attendance(s1.getId(), c1.getId(), yesterday, AttendanceStatus.PRESENT));
        data.attendance.add(new Attendance(s2.getId(), c1.getId(), yesterday, AttendanceStatus.LATE));
        data.attendance.add(new Attendance(s3.getId(), c2.getId(), yesterday, AttendanceStatus.ABSENT));

        data.notices.add(new Notice("Welcome to Student Portal", "Welcome to the new student portal system. Explore your dashboard.", admin.getId(), "ALL", NoticePriority.NORMAL));
        data.notices.add(new Notice("Exam Schedule", "Midterm exams start next week. Check your course page.", admin.getId(), "STUDENT", NoticePriority.HIGH));
        data.notices.add(new Notice("Faculty Meeting", "Faculty meeting on Friday 3pm.", admin.getId(), "TEACHER", NoticePriority.NORMAL));

        recalculateGpa(s1);
        recalculateGpa(s2);
        recalculateGpa(s3);
        save();
    }

    public PortalData getData() {
        return data;
    }

    public List<User> getAllUsers() {
        List<User> all = new ArrayList<>();
        all.addAll(data.admins);
        all.addAll(data.teachers);
        all.addAll(data.students);
        return all;
    }

    public User login(String username, String password) {
        for (User u : getAllUsers()) {
            if (u.getUsername().equalsIgnoreCase(username) && u.getPassword().equals(password) && u.isActive()) {
                currentUser = u;
                return u;
            }
        }
        return null;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public User findUserById(String id) {
        if (id == null) return null;
        for (User u : getAllUsers()) {
            if (id.equals(u.getId())) return u;
        }
        return null;
    }

    public boolean usernameExists(String username) {
        for (User u : getAllUsers()) {
            if (u.getUsername().equalsIgnoreCase(username)) return true;
        }
        return false;
    }

    public Course findCourseById(String id) {
        if (id == null) return null;
        for (Course c : data.courses) {
            if (id.equals(c.getId())) return c;
        }
        return null;
    }

    public List<Course> coursesByTeacher(String teacherId) {
        List<Course> out = new ArrayList<>();
        for (Course c : data.courses) {
            if (teacherId.equals(c.getTeacherId())) out.add(c);
        }
        return out;
    }

    public List<Enrollment> enrollmentsByStudent(String studentId) {
        List<Enrollment> out = new ArrayList<>();
        for (Enrollment e : data.enrollments) {
            if (studentId.equals(e.getStudentId())) out.add(e);
        }
        return out;
    }

    public List<Enrollment> enrollmentsByCourse(String courseId) {
        List<Enrollment> out = new ArrayList<>();
        for (Enrollment e : data.enrollments) {
            if (courseId.equals(e.getCourseId())) out.add(e);
        }
        return out;
    }

    public Enrollment findEnrollment(String studentId, String courseId) {
        for (Enrollment e : data.enrollments) {
            if (studentId.equals(e.getStudentId()) && courseId.equals(e.getCourseId())) return e;
        }
        return null;
    }

    public List<Grade> gradesByStudent(String studentId) {
        List<Grade> out = new ArrayList<>();
        for (Grade g : data.grades) {
            if (studentId.equals(g.getStudentId())) out.add(g);
        }
        return out;
    }

    public Grade findGrade(String studentId, String courseId) {
        for (Grade g : data.grades) {
            if (studentId.equals(g.getStudentId()) && courseId.equals(g.getCourseId())) return g;
        }
        return null;
    }

    public double recalculateGpa(Student s) {
        if (s == null) return 0.0;
        double pts = 0.0;
        int crSum = 0;
        for (Grade g : gradesByStudent(s.getId())) {
            Course c = findCourseById(g.getCourseId());
            int cr = c != null ? c.getCredits() : 0;
            crSum += cr;
            pts += Grade.letterToPoints(g.getLetterGrade()) * cr;
        }
        double gpa = crSum > 0 ? pts / crSum : 0.0;
        s.setGpa(gpa);
        return gpa;
    }

    public List<Attendance> attendanceByStudent(String studentId) {
        List<Attendance> out = new ArrayList<>();
        for (Attendance a : data.attendance) {
            if (studentId.equals(a.getStudentId())) out.add(a);
        }
        return out;
    }

    public List<Notice> noticesForRole(Role role) {
        List<Notice> out = new ArrayList<>();
        String roleName = role != null ? role.name() : "ALL";
        for (Notice n : data.notices) {
            if (!n.isActive()) continue;
            if ("ALL".equals(n.getTargetRole()) || roleName.equals(n.getTargetRole())) {
                out.add(n);
            }
        }
        Collections.sort(out, (a, b) -> String.valueOf(b.getCreatedAt()).compareTo(String.valueOf(a.getCreatedAt())));
        return out;
    }

    public void addUser(User u) {
        if (u instanceof Admin) data.admins.add((Admin) u);
        else if (u instanceof Teacher) data.teachers.add((Teacher) u);
        else if (u instanceof Student) data.students.add((Student) u);
        save();
    }

    public boolean deleteUser(User u) {
        if (u.getRole() == Role.ADMIN && data.admins.size() <= 1) return false;
        data.admins.removeIf(x -> x.getId().equals(u.getId()));
        data.teachers.removeIf(x -> x.getId().equals(u.getId()));
        data.students.removeIf(x -> x.getId().equals(u.getId()));
        save();
        return true;
    }
}
