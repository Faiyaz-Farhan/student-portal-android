package com.studentportal.android.ui.teacher;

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
import com.studentportal.android.model.Enrollment;
import com.studentportal.android.model.Student;
import com.studentportal.android.model.Teacher;
import com.studentportal.android.model.User;
import com.studentportal.android.ui.common.UiHelpers;

import java.util.HashSet;
import java.util.Set;

public class TeacherStudentsFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_container, container, false);
        LinearLayout root = view.findViewById(R.id.contentContainer);
        PortalRepository repo = PortalRepository.getInstance(requireContext());
        Teacher t = (Teacher) repo.getCurrentUser();
        if (t == null) return view;

        UiHelpers.addSectionTitle(root, "Students in My Courses");
        Set<String> seen = new HashSet<>();
        for (Course c : repo.coursesByTeacher(t.getId())) {
            for (Enrollment en : repo.enrollmentsByCourse(c.getId())) {
                if (!"ACTIVE".equals(en.getStatus()) || seen.contains(en.getStudentId())) continue;
                User u = repo.findUserById(en.getStudentId());
                if (!(u instanceof Student)) continue;
                Student s = (Student) u;
                seen.add(s.getId());
                UiHelpers.addInfoCard(
                        root,
                        s.getFullName() + " (" + s.getStudentNumber() + ")",
                        "Major: " + s.getMajor() + " | Year: " + s.getYear() + "\nEmail: " + s.getEmail()
                );
            }
        }
        if (seen.isEmpty()) UiHelpers.addEmptyCard(root, "No students enrolled yet.");
        return view;
    }
}
