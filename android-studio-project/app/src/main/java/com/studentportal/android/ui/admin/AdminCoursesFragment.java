package com.studentportal.android.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.studentportal.android.R;
import com.studentportal.android.data.PortalRepository;
import com.studentportal.android.model.Course;
import com.studentportal.android.model.Enrollment;
import com.studentportal.android.model.Teacher;
import com.studentportal.android.model.User;
import com.studentportal.android.ui.common.UiHelpers;

import java.util.List;

public class AdminCoursesFragment extends Fragment {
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
        UiHelpers.addSectionTitle(root, "All Courses");
        List<Course> courses = repo.getData().courses;
        List<Teacher> teachers = repo.getData().teachers;

        if (courses.isEmpty()) {
            UiHelpers.addEmptyCard(root, "No courses available.");
            return;
        }
        for (Course c : courses) {
            User t = repo.findUserById(c.getTeacherId());
            long enrolled = 0;
            for (Enrollment e : repo.enrollmentsByCourse(c.getId())) {
                if ("ACTIVE".equals(e.getStatus())) enrolled++;
            }
            String body = "Credits: " + c.getCredits() + " | " + c.getSemester()
                    + "\nTeacher: " + (t != null ? t.getFullName() : "Unassigned")
                    + "\nEnrolled: " + enrolled + "/" + c.getCapacity();
            MaterialCardView card = UiHelpers.addInfoCard(root, c.getCode() + " - " + c.getName(), body);
            LinearLayout cardBody = card.findViewById(R.id.cardBody);

            if (!teachers.isEmpty()) {
                Spinner spTeacher = UiHelpers.addSpinner(cardBody, "Reassign Teacher", teachers);
                int idx = -1;
                for (int i = 0; i < teachers.size(); i++) {
                    if (teachers.get(i).getId().equals(c.getTeacherId())) { idx = i; break; }
                }
                if (idx >= 0) spTeacher.setSelection(idx);
                final int initialIdx = idx;
                spTeacher.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    private boolean first = true;
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        if (first) { first = false; return; }
                        if (position == initialIdx) return;
                        Teacher chosen = teachers.get(position);
                        c.setTeacherId(chosen.getId());
                        repo.save();
                        Toast.makeText(requireContext(), "Teacher reassigned.", Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {}
                });
            }

            UiHelpers.addButton(cardBody, "Delete Course", R.color.danger, v -> {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Delete Course")
                        .setMessage("Delete course " + c.getCode() + "?")
                        .setPositiveButton("Delete", (d, w) -> {
                            repo.getData().courses.remove(c);
                            repo.save();
                            render();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        }
    }
}
