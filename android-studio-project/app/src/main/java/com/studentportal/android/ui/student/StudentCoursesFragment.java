package com.studentportal.android.ui.student;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.studentportal.android.R;
import com.studentportal.android.data.PortalRepository;
import com.studentportal.android.model.Course;
import com.studentportal.android.model.Enrollment;
import com.studentportal.android.model.Student;
import com.studentportal.android.model.User;
import com.studentportal.android.ui.common.UiHelpers;

import java.util.List;

public class StudentCoursesFragment extends Fragment {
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
        Student s = (Student) repo.getCurrentUser();
        if (s == null) return;

        UiHelpers.addSectionTitle(root, "Enrolled Courses");
        List<Enrollment> enrollments = repo.enrollmentsByStudent(s.getId());
        if (enrollments.isEmpty()) {
            UiHelpers.addEmptyCard(root, "No enrolled courses.");
        } else {
            for (Enrollment en : enrollments) {
                Course c = repo.findCourseById(en.getCourseId());
                if (c == null) continue;
                User t = repo.findUserById(c.getTeacherId());
                String teacherName = t != null ? t.getFullName() : "Unassigned";
                String body = "Credits: " + c.getCredits() + " | " + c.getSemester()
                        + "\nTeacher: " + teacherName
                        + "\nStatus: " + en.getStatus() + " | Enrolled: " + en.getEnrolledDate()
                        + (c.getDescription() != null && !c.getDescription().isEmpty() ? "\n" + c.getDescription() : "");
                UiHelpers.addInfoCard(root, c.getCode() + " - " + c.getName(), body);
            }
        }

        UiHelpers.addSectionTitle(root, "Available Courses");
        boolean anyAvailable = false;
        for (Course c : repo.getData().courses) {
            if (!c.isActive() || repo.findEnrollment(s.getId(), c.getId()) != null) continue;
            anyAvailable = true;
            User t = repo.findUserById(c.getTeacherId());
            String teacherName = t != null ? t.getFullName() : "Unassigned";
            MaterialCardView card = UiHelpers.addInfoCard(
                    root,
                    c.getCode() + " - " + c.getName(),
                    "Credits: " + c.getCredits() + " | " + c.getSemester() + "\nTeacher: " + teacherName
            );
            LinearLayout cardBody = card.findViewById(R.id.cardBody);
            UiHelpers.addButton(cardBody, "Enroll", R.color.accent, v -> {
                repo.getData().enrollments.add(new Enrollment(s.getId(), c.getId()));
                repo.save();
                Toast.makeText(requireContext(), "Enrolled in " + c.getCode(), Toast.LENGTH_SHORT).show();
                render();
            });
        }
        if (!anyAvailable) {
            UiHelpers.addEmptyCard(root, "No additional courses available.");
        }
    }
}
