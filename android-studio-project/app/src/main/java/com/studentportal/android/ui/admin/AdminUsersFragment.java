package com.studentportal.android.ui.admin;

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
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.studentportal.android.R;
import com.studentportal.android.data.PortalRepository;
import com.studentportal.android.model.Admin;
import com.studentportal.android.model.Student;
import com.studentportal.android.model.Teacher;
import com.studentportal.android.model.User;
import com.studentportal.android.ui.common.UiHelpers;

import java.util.Arrays;
import java.util.List;

public class AdminUsersFragment extends Fragment {
    private PortalRepository repo;
    private LinearLayout root;
    private String selectedFilter = "ALL";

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

        LinearLayout form = UiHelpers.addFormCard(root, "Add New User");
        EditText etUser = UiHelpers.addInput(form, "Username", "", InputType.TYPE_CLASS_TEXT);
        EditText etPass = UiHelpers.addInput(form, "Password", "", InputType.TYPE_CLASS_TEXT);
        EditText etName = UiHelpers.addInput(form, "Full Name", "", InputType.TYPE_CLASS_TEXT);
        EditText etEmail = UiHelpers.addInput(form, "Email", "", InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        List<String> roles = Arrays.asList("STUDENT", "TEACHER", "ADMIN");
        Spinner spRole = UiHelpers.addSpinner(form, "Role", roles);
        EditText etExtra = UiHelpers.addInput(form, "Major / Department", "", InputType.TYPE_CLASS_TEXT);

        UiHelpers.addButton(form, "Add User", R.color.accent, v -> {
            String u = etUser.getText().toString().trim();
            String p = etPass.getText().toString().trim();
            String n = etName.getText().toString().trim();
            String em = etEmail.getText().toString().trim();
            String ex = etExtra.getText().toString().trim();
            if (u.isEmpty() || p.isEmpty() || n.isEmpty()) {
                Toast.makeText(requireContext(), "Username, password, and full name are required.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (repo.usernameExists(u)) {
                Toast.makeText(requireContext(), "Username already exists.", Toast.LENGTH_SHORT).show();
                return;
            }
            String role = (String) spRole.getSelectedItem();
            int nextNum = repo.getAllUsers().size() + 1;
            User created;
            if ("STUDENT".equals(role)) {
                created = new Student(u, p, n, em, "", "S" + nextNum, ex.isEmpty() ? "Undeclared" : ex, 1);
            } else if ("TEACHER".equals(role)) {
                created = new Teacher(u, p, n, em, "", "T" + nextNum, ex.isEmpty() ? "General" : ex, "Lecturer");
            } else {
                created = new Admin(u, p, n, em, "");
            }
            repo.addUser(created);
            Toast.makeText(requireContext(), "User added.", Toast.LENGTH_SHORT).show();
            render();
        });

        UiHelpers.addSectionTitle(root, "User List");
        List<String> filters = Arrays.asList("ALL", "STUDENT", "TEACHER", "ADMIN");
        Spinner spFilter = UiHelpers.addSpinner(root, "Filter by Role", filters);
        spFilter.setSelection(filters.indexOf(selectedFilter));

        LinearLayout listBox = new LinearLayout(requireContext());
        listBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(listBox);

        Runnable renderList = () -> {
            listBox.removeAllViews();
            for (User u : repo.getAllUsers()) {
                if (!"ALL".equals(selectedFilter) && !u.getRole().name().equals(selectedFilter)) continue;
                String status = u.isActive() ? "Active" : "Inactive";
                MaterialCardView card = UiHelpers.addInfoCard(
                        listBox,
                        u.getFullName() + "  [" + status + "]",
                        "@" + u.getUsername() + " | " + u.getRole().name()
                                + (u.getEmail() != null && !u.getEmail().isEmpty() ? "\n" + u.getEmail() : "")
                );
                LinearLayout body = card.findViewById(R.id.cardBody);
                UiHelpers.addButton(body, u.isActive() ? "Deactivate" : "Activate", R.color.primary, v -> {
                    u.setActive(!u.isActive());
                    repo.save();
                    render();
                });
                UiHelpers.addButton(body, "Delete", R.color.danger, v -> {
                    new AlertDialog.Builder(requireContext())
                            .setTitle("Delete User")
                            .setMessage("Delete user " + u.getUsername() + "?")
                            .setPositiveButton("Delete", (d, w) -> {
                                if (!repo.deleteUser(u)) {
                                    Toast.makeText(requireContext(), "Cannot delete the last admin.", Toast.LENGTH_SHORT).show();
                                } else {
                                    render();
                                }
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                });
            }
        };

        spFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedFilter = filters.get(position);
                renderList.run();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
}
