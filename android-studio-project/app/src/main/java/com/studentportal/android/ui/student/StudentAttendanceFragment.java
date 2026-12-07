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
import com.studentportal.android.model.Attendance;
import com.studentportal.android.model.AttendanceStatus;
import com.studentportal.android.model.Course;
import com.studentportal.android.model.Student;
import com.studentportal.android.ui.common.UiHelpers;

import java.util.List;

public class StudentAttendanceFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_container, container, false);
        LinearLayout root = view.findViewById(R.id.contentContainer);
        PortalRepository repo = PortalRepository.getInstance(requireContext());
        Student s = (Student) repo.getCurrentUser();
        if (s == null) return view;

        List<Attendance> records = repo.attendanceByStudent(s.getId());
        int present = 0, absent = 0, late = 0;
        for (Attendance a : records) {
            if (a.getStatus() == AttendanceStatus.PRESENT) present++;
            else if (a.getStatus() == AttendanceStatus.ABSENT) absent++;
            else if (a.getStatus() == AttendanceStatus.LATE) late++;
        }

        UiHelpers.addInfoCard(
                root,
                "Attendance Summary",
                "Present: " + present + " | Absent: " + absent + " | Late: " + late + " | Total: " + records.size()
        );

        UiHelpers.addSectionTitle(root, "Attendance Records");
        if (records.isEmpty()) {
            UiHelpers.addEmptyCard(root, "No attendance records.");
            return view;
        }
        for (Attendance a : records) {
            Course c = repo.findCourseById(a.getCourseId());
            String code = c != null ? c.getCode() : a.getCourseId();
            String body = "Date: " + a.getDate()
                    + (a.getNote() != null && !a.getNote().isEmpty() ? "\nNote: " + a.getNote() : "");
            UiHelpers.addInfoCard(root, code + "  [" + a.getStatus().name() + "]", body);
        }
        return view;
    }
}
