package com.studentportal.android.ui.student;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.studentportal.android.R;
import com.studentportal.android.data.PortalRepository;
import com.studentportal.android.model.Course;
import com.studentportal.android.model.Grade;
import com.studentportal.android.model.Student;
import com.studentportal.android.ui.common.UiHelpers;

import java.util.List;
import java.util.Locale;

public class StudentGradesFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_container, container, false);
        LinearLayout root = view.findViewById(R.id.contentContainer);
        PortalRepository repo = PortalRepository.getInstance(requireContext());
        Student s = (Student) repo.getCurrentUser();
        if (s == null) return view;

        List<Grade> grades = repo.gradesByStudent(s.getId());
        double gpa = repo.recalculateGpa(s);
        repo.save();

        UiHelpers.addInfoCard(
                root,
                "Current GPA: " + String.format(Locale.US, "%.2f", gpa),
                "Based on " + grades.size() + " graded course(s)"
        );

        UiHelpers.addSectionTitle(root, "Course Grades");
        if (grades.isEmpty()) {
            UiHelpers.addEmptyCard(root, "No grades recorded yet.");
            return view;
        }
        for (Grade g : grades) {
            Course c = repo.findCourseById(g.getCourseId());
            String title = (c != null ? c.getCode() + " - " + c.getName() : g.getCourseId())
                    + "  [" + g.getLetterGrade() + "]";
            String body = "Score: " + String.format(Locale.US, "%.1f", g.getScore())
                    + " | Date: " + g.getGradedDate()
                    + (g.getRemarks() != null && !g.getRemarks().isEmpty() ? "\nRemarks: " + g.getRemarks() : "");
            UiHelpers.addInfoCard(root, title, body);
        }
        return view;
    }
}
