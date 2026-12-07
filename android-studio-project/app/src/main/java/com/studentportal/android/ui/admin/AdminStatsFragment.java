package com.studentportal.android.ui.admin;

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
import com.studentportal.android.model.Enrollment;
import com.studentportal.android.model.User;
import com.studentportal.android.ui.common.UiHelpers;

public class AdminStatsFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_container, container, false);
        LinearLayout root = view.findViewById(R.id.contentContainer);
        PortalRepository repo = PortalRepository.getInstance(requireContext());
        PortalRepository.PortalData d = repo.getData();

        long activeUsers = 0;
        for (User u : repo.getAllUsers()) if (u.isActive()) activeUsers++;
        long activeEnrollments = 0;
        for (Enrollment e : d.enrollments) if ("ACTIVE".equals(e.getStatus())) activeEnrollments++;

        UiHelpers.addSectionTitle(root, "System Statistics");
        String body = "Total Users: " + repo.getAllUsers().size()
                + "\nStudents: " + d.students.size()
                + "\nTeachers: " + d.teachers.size()
                + "\nAdmins: " + d.admins.size()
                + "\nActive Users: " + activeUsers
                + "\nTotal Courses: " + d.courses.size()
                + "\nTotal Enrollments: " + d.enrollments.size()
                + "\nActive Enrollments: " + activeEnrollments
                + "\nTotal Grades: " + d.grades.size()
                + "\nAttendance Records: " + d.attendance.size()
                + "\nNotices: " + d.notices.size();
        UiHelpers.addInfoCard(root, "Portal Overview", body);
        return view;
    }
}
