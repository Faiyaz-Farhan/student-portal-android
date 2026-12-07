package com.studentportal.android.ui.teacher;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.studentportal.android.R;
import com.studentportal.android.data.PortalRepository;
import com.studentportal.android.model.Course;
import com.studentportal.android.model.Enrollment;
import com.studentportal.android.model.Grade;
import com.studentportal.android.model.Student;
import com.studentportal.android.model.Teacher;
import com.studentportal.android.model.User;
import com.studentportal.android.ui.common.UiHelpers;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TeacherGradesFragment extends Fragment {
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
        LinearLayout form = UiHelpers.addFormCard(root, "Grade Entry");
        if (courses.isEmpty()) {
            UiHelpers.addEmptyCard(form, "Assign or add a course first.");
            return;
        }

        Spinner spCourse = UiHelpers.addSpinner(form, "Course", courses);
        List<Student> studentList = new ArrayList<>();
        Spinner spStudent = UiHelpers.addSpinner(form, "Student", studentList);
        ArrayAdapter<Student> studentAdapter = (ArrayAdapter<Student>) spStudent.getAdapter();

        spCourse.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                Course sel = courses.get(position);
                studentList.clear();
                for (Enrollment en : repo.enrollmentsByCourse(sel.getId())) {
                    if (!"ACTIVE".equals(en.getStatus())) continue;
                    User u = repo.findUserById(en.getStudentId());
                    if (u instanceof Student) studentList.add((Student) u);
                }
                studentAdapter.notifyDataSetChanged();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        EditText etScore = UiHelpers.addInput(form, "Score (0 - 100)", "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText etRemarks = UiHelpers.addInput(form, "Remarks (optional)", "", InputType.TYPE_CLASS_TEXT);

        UiHelpers.addButton(form, "Save Grade", R.color.accent, v -> {
            Course c = (Course) spCourse.getSelectedItem();
            Student s = (Student) spStudent.getSelectedItem();
            if (c == null || s == null) {
                Toast.makeText(requireContext(), "Select course and student.", Toast.LENGTH_SHORT).show();
                return;
            }
            double score;
            try {
                score = Double.parseDouble(etScore.getText().toString().trim());
            } catch (NumberFormatException ex) {
                Toast.makeText(requireContext(), "Score must be a number.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (score < 0 || score > 100) {
                Toast.makeText(requireContext(), "Score must be 0-100.", Toast.LENGTH_SHORT).show();
                return;
            }
            String remarks = etRemarks.getText().toString().trim();
            Enrollment en = repo.findEnrollment(s.getId(), c.getId());
            Grade existing = repo.findGrade(s.getId(), c.getId());
            if (existing != null) {
                existing.setScore(score);
                existing.setRemarks(remarks);
                existing.setGradedBy(t.getId());
                existing.setGradedDate(new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));
            } else {
                Grade g = new Grade(s.getId(), c.getId(), en != null ? en.getId() : null, score, t.getId());
                g.setRemarks(remarks);
                repo.getData().grades.add(g);
            }
            repo.recalculateGpa(s);
            repo.save();
            Toast.makeText(requireContext(), "Grade saved.", Toast.LENGTH_SHORT).show();
            render();
        });

        UiHelpers.addSectionTitle(root, "Recorded Grades");
        boolean any = false;
        for (Grade g : repo.getData().grades) {
            boolean mine = false;
            for (Course c : courses) {
                if (c.getId().equals(g.getCourseId())) { mine = true; break; }
            }
            if (!mine) continue;
            any = true;
            Course c = repo.findCourseById(g.getCourseId());
            User st = repo.findUserById(g.getStudentId());
            String title = (st != null ? st.getFullName() : g.getStudentId()) + "  [" + g.getLetterGrade() + "]";
            String body = (c != null ? c.getCode() : g.getCourseId())
                    + " | Score: " + String.format(Locale.US, "%.1f", g.getScore())
                    + " | " + g.getGradedDate();
            UiHelpers.addInfoCard(root, title, body);
        }
        if (!any) UiHelpers.addEmptyCard(root, "No grades recorded yet.");
    }
}
