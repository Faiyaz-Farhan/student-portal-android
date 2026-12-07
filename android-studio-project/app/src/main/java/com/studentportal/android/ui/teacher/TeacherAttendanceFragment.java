package com.studentportal.android.ui.teacher;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.studentportal.android.R;
import com.studentportal.android.data.PortalRepository;
import com.studentportal.android.model.Attendance;
import com.studentportal.android.model.AttendanceStatus;
import com.studentportal.android.model.Course;
import com.studentportal.android.model.Enrollment;
import com.studentportal.android.model.Student;
import com.studentportal.android.model.Teacher;
import com.studentportal.android.model.User;
import com.studentportal.android.ui.common.UiHelpers;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TeacherAttendanceFragment extends Fragment {
    private PortalRepository repo;
    private LinearLayout root;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_container, container, false);
        root = view.findViewById(R.id.contentContainer);
        repo = PortalRepository.getInstance(requireContext());
        render();
        return view;
    }

    private void render() {
        root.removeAllViews();
        Teacher t = (Teacher) repo.getCurrentUser();
        if (t == null) return;

        List<Course> courses = repo.coursesByTeacher(t.getId());
        LinearLayout form = UiHelpers.addFormCard(root, "Mark Attendance");
        if (courses.isEmpty()) {
            UiHelpers.addEmptyCard(form, "No courses assigned.");
            return;
        }

        Spinner spCourse = UiHelpers.addSpinner(form, "Course", courses);
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        EditText etDate = UiHelpers.addInput(form, "Date (YYYY-MM-DD)", today, InputType.TYPE_CLASS_DATETIME);

        LinearLayout studentsBox = new LinearLayout(requireContext());
        studentsBox.setOrientation(LinearLayout.VERTICAL);
        form.addView(studentsBox);

        Map<String, Spinner> statusSpinners = new LinkedHashMap<>();
        Runnable populateStudents = () -> {
            studentsBox.removeAllViews();
            statusSpinners.clear();
            Course c = (Course) spCourse.getSelectedItem();
            if (c == null) return;
            String dateStr = etDate.getText().toString().trim();
            List<AttendanceStatus> statuses = new ArrayList<>(Arrays.asList(AttendanceStatus.values()));
            for (Enrollment en : repo.enrollmentsByCourse(c.getId())) {
                if (!"ACTIVE".equals(en.getStatus())) continue;
                User u = repo.findUserById(en.getStudentId());
                if (!(u instanceof Student)) continue;
                Student s = (Student) u;
                AttendanceStatus cur = AttendanceStatus.PRESENT;
                for (Attendance a : repo.getData().attendance) {
                    if (s.getId().equals(a.getStudentId()) && c.getId().equals(a.getCourseId()) && dateStr.equals(a.getDate())) {
                        cur = a.getStatus();
                        break;
                    }
                }
                Spinner sp = UiHelpers.addSpinner(studentsBox, s.getFullName() + " (" + s.getStudentNumber() + ")", statuses);
                sp.setSelection(statuses.indexOf(cur));
                statusSpinners.put(s.getId(), sp);
            }
            if (statusSpinners.isEmpty()) {
                UiHelpers.addEmptyCard(studentsBox, "No active students enrolled.");
            }
        };

        spCourse.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                populateStudents.run();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        UiHelpers.addButton(form, "Save Attendance", R.color.accent, v -> {
            Course c = (Course) spCourse.getSelectedItem();
            String dateStr = etDate.getText().toString().trim();
            if (c == null || dateStr.isEmpty()) {
                Toast.makeText(requireContext(), "Course and date are required.", Toast.LENGTH_SHORT).show();
                return;
            }
            for (Map.Entry<String, Spinner> entry : statusSpinners.entrySet()) {
                String sid = entry.getKey();
                AttendanceStatus st = (AttendanceStatus) entry.getValue().getSelectedItem();
                repo.getData().attendance.removeIf(a ->
                        sid.equals(a.getStudentId()) && c.getId().equals(a.getCourseId()) && dateStr.equals(a.getDate()));
                repo.getData().attendance.add(new Attendance(sid, c.getId(), dateStr, st));
            }
            repo.save();
            Toast.makeText(requireContext(), "Attendance saved.", Toast.LENGTH_SHORT).show();
        });
    }
}
