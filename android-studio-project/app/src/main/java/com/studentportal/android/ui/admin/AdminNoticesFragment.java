package com.studentportal.android.ui.admin;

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
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;
import com.studentportal.android.R;
import com.studentportal.android.data.PortalRepository;
import com.studentportal.android.model.Notice;
import com.studentportal.android.model.NoticePriority;
import com.studentportal.android.model.User;
import com.studentportal.android.ui.common.UiHelpers;

import java.util.Arrays;
import java.util.List;

public class AdminNoticesFragment extends Fragment {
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
        User current = repo.getCurrentUser();

        LinearLayout form = UiHelpers.addFormCard(root, "Post Notice");
        EditText etTitle = UiHelpers.addInput(form, "Title", "", InputType.TYPE_CLASS_TEXT);
        EditText etContent = UiHelpers.addInput(form, "Content", "",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        Spinner spTarget = UiHelpers.addSpinner(form, "Target Role", Arrays.asList("ALL", "STUDENT", "TEACHER", "ADMIN"));
        Spinner spPrio = UiHelpers.addSpinner(form, "Priority", Arrays.asList(NoticePriority.values()));
        spPrio.setSelection(Arrays.asList(NoticePriority.values()).indexOf(NoticePriority.NORMAL));

        UiHelpers.addButton(form, "Post Notice", R.color.accent, v -> {
            String title = etTitle.getText().toString().trim();
            if (title.isEmpty()) {
                Toast.makeText(requireContext(), "Title required.", Toast.LENGTH_SHORT).show();
                return;
            }
            Notice n = new Notice(
                    title,
                    etContent.getText().toString().trim(),
                    current != null ? current.getId() : "",
                    (String) spTarget.getSelectedItem(),
                    (NoticePriority) spPrio.getSelectedItem()
            );
            repo.getData().notices.add(n);
            repo.save();
            Toast.makeText(requireContext(), "Notice posted.", Toast.LENGTH_SHORT).show();
            render();
        });

        UiHelpers.addSectionTitle(root, "Posted Notices");
        List<Notice> notices = repo.getData().notices;
        if (notices.isEmpty()) {
            UiHelpers.addEmptyCard(root, "No notices.");
            return;
        }
        for (Notice n : notices) {
            String date = n.getCreatedAt() != null && n.getCreatedAt().length() >= 10
                    ? n.getCreatedAt().substring(0, 10) : "";
            MaterialCardView card = UiHelpers.addInfoCard(
                    root,
                    n.getTitle() + "  [" + n.getPriority().name() + "]",
                    "Target: " + n.getTargetRole() + " | " + date + "\n" + n.getContent()
            );
            LinearLayout cardBody = card.findViewById(R.id.cardBody);
            UiHelpers.addButton(cardBody, "Delete", R.color.danger, v -> {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Delete Notice")
                        .setMessage("Delete this notice?")
                        .setPositiveButton("Delete", (d, w) -> {
                            repo.getData().notices.remove(n);
                            repo.save();
                            render();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        }
    }
}
