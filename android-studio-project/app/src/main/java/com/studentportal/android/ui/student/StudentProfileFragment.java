package com.studentportal.android.ui.student;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.studentportal.android.R;
import com.studentportal.android.data.PortalRepository;
import com.studentportal.android.model.Student;
import com.studentportal.android.ui.common.UiHelpers;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class StudentProfileFragment extends Fragment {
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

        double gpa = repo.recalculateGpa(s);
        String summary = "Username: " + s.getUsername()
                + "\nStudent No.: " + s.getStudentNumber()
                + "\nMajor: " + s.getMajor()
                + "\nYear: " + s.getYear()
                + "\nEnrolled Date: " + s.getEnrollmentDate()
                + "\nGPA: " + String.format(Locale.US, "%.2f", gpa);
        UiHelpers.addInfoCard(root, s.getFullName(), summary);

        LinearLayout form = UiHelpers.addFormCard(root, "Update Profile");
        EditText etName = UiHelpers.addInput(form, "Full Name", s.getFullName(), InputType.TYPE_CLASS_TEXT);
        EditText etEmail = UiHelpers.addInput(form, "Email", s.getEmail(), InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText etPhone = UiHelpers.addInput(form, "Phone", s.getPhone(), InputType.TYPE_CLASS_PHONE);
        EditText etMajor = UiHelpers.addInput(form, "Major", s.getMajor(), InputType.TYPE_CLASS_TEXT);
        List<Integer> years = Arrays.asList(1, 2, 3, 4);
        Spinner spYear = UiHelpers.addSpinner(form, "Year", years);
        int yearIdx = years.indexOf(s.getYear());
        if (yearIdx >= 0) spYear.setSelection(yearIdx);

        UiHelpers.addButton(form, "Save Changes", R.color.accent, v -> {
            s.setFullName(etName.getText().toString().trim());
            s.setEmail(etEmail.getText().toString().trim());
            s.setPhone(etPhone.getText().toString().trim());
            s.setMajor(etMajor.getText().toString().trim());
            s.setYear((Integer) spYear.getSelectedItem());
            repo.save();
            Toast.makeText(requireContext(), "Profile updated successfully.", Toast.LENGTH_SHORT).show();
            render();
        });
    }
}
