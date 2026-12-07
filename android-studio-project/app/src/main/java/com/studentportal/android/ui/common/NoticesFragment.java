package com.studentportal.android.ui.common;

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
import com.studentportal.android.model.Notice;
import com.studentportal.android.model.User;

import java.util.List;

public class NoticesFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_container, container, false);
        LinearLayout root = view.findViewById(R.id.contentContainer);
        PortalRepository repo = PortalRepository.getInstance(requireContext());
        User u = repo.getCurrentUser();

        UiHelpers.addSectionTitle(root, "Notices & Announcements");
        List<Notice> notices = repo.noticesForRole(u != null ? u.getRole() : null);
        if (notices.isEmpty()) {
            UiHelpers.addEmptyCard(root, "No notices available.");
            return view;
        }
        for (Notice n : notices) {
            String date = n.getCreatedAt() != null && n.getCreatedAt().length() >= 10
                    ? n.getCreatedAt().substring(0, 10) : "";
            UiHelpers.addInfoCard(
                    root,
                    n.getTitle() + "  [" + n.getPriority().name() + "]",
                    date + "\n" + n.getContent()
            );
        }
        return view;
    }
}
