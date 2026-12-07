package com.studentportal.android.ui.teacher;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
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
import com.studentportal.android.ui.common.UiHelpers;

import java.util.List;

public class TeacherCoursesFragment extends Fragment {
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

        LinearLayout form = UiHelpers.addFormCard(root, "Add New Course");
        EditText etCode = UiHelpers.addInput(form, "Code (e.g. CS301)", "", InputType.TYPE_CLASS_TEXT);
        EditText etName = UiHelpers.addInput(form, "Course Name", "", InputType.TYPE_CLASS_TEXT);
        EditText etDesc = UiHelpers.addInput(form, "Description", "", InputType.TYPE_CLASS_TEXT);
        EditText etCredits = UiHelpers.addInput(form, "Credits", "3", InputType.TYPE_CLASS_NUMBER);
        EditText etSemester = UiHelpers.addInput(form, "Semester", "Fall 2026", InputType.TYPE_CLASS_TEXT);
        EditText etCapacity = UiHelpers.addInput(form, "Capacity", "30", InputType.TYPE_CLASS_NUMBER);

        UiHelpers.addButton(form, "Add Course", R.color.accent, v -> {
            String code = etCode.getText().toString().trim();
            String name = etName.getText().toString().trim();
            if (code.isEmpty() || name.isEmpty()) {
                Toast.makeText(requireContext(), "Code and name are required.", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                int credits = Integer.parseInt(etCredits.getText().toString().trim());
                int cap = Integer.parseInt(etCapacity.getText().toString().trim());
                Course c = new Course(code, name, etDesc.getText().toString().trim(),
                        credits, t.getId(), etSemester.getText().toString().trim(), cap);
                repo.getData().courses.add(c);
                repo.save();
                Toast.makeText(requireContext(), "Course added.", Toast.LENGTH_SHORT).show();
                render();
            } catch (NumberFormatException ex) {
                Toast.makeText(requireContext(), "Credits and capacity must be numbers.", Toast.LENGTH_SHORT).show();
            }
        });

        UiHelpers.addSectionTitle(root, "My Courses");
        List<Course> courses = repo.coursesByTeacher(t.getId());
        if (courses.isEmpty()) {
            UiHelpers.addEmptyCard(root, "No courses assigned.");
            return;
        }
        for (Course c : courses) {
            long enrolled = 0;
            for (Enrollment e : repo.enrollmentsByCourse(c.getId())) {
                if ("ACTIVE".equals(e.getStatus())) enrolled++;
            }
            String body = "Credits: " + c.getCredits() + " | " + c.getSemester()
                    + "\nEnrolled: " + enrolled + "/" + c.getCapacity()
                    + (c.getDescription() != null && !c.getDescription().isEmpty() ? "\n" + c.getDescription() : "");
            MaterialCardView card = UiHelpers.addInfoCard(root, c.getCode() + " - " + c.getName(), body);
            LinearLayout cardBody = card.findViewById(R.id.cardBody);
            UiHelpers.addButton(cardBody, "Delete", R.color.danger, v -> {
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
