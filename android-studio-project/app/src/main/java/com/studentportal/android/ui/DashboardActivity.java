package com.studentportal.android.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.studentportal.android.R;
import com.studentportal.android.data.PortalRepository;
import com.studentportal.android.model.Role;
import com.studentportal.android.model.User;
import com.studentportal.android.ui.admin.AdminCoursesFragment;
import com.studentportal.android.ui.admin.AdminNoticesFragment;
import com.studentportal.android.ui.admin.AdminStatsFragment;
import com.studentportal.android.ui.admin.AdminUsersFragment;
import com.studentportal.android.ui.common.NoticesFragment;
import com.studentportal.android.ui.student.StudentAttendanceFragment;
import com.studentportal.android.ui.student.StudentCoursesFragment;
import com.studentportal.android.ui.student.StudentGradesFragment;
import com.studentportal.android.ui.student.StudentProfileFragment;
import com.studentportal.android.ui.teacher.TeacherAttendanceFragment;
import com.studentportal.android.ui.teacher.TeacherCoursesFragment;
import com.studentportal.android.ui.teacher.TeacherGradesFragment;
import com.studentportal.android.ui.teacher.TeacherStudentsFragment;

public class DashboardActivity extends AppCompatActivity {
    private PortalRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        repo = PortalRepository.getInstance(this);
        User current = repo.getCurrentUser();
        if (current == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(current.getFullName());
        toolbar.setSubtitle(current.getRole().name());
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                repo.logout();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return true;
            }
            return false;
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        Role role = current.getRole();
        if (role == Role.STUDENT) {
            bottomNav.inflateMenu(R.menu.menu_student);
            showFragment(new StudentProfileFragment());
        } else if (role == Role.TEACHER) {
            bottomNav.inflateMenu(R.menu.menu_teacher);
            showFragment(new TeacherCoursesFragment());
        } else {
            bottomNav.inflateMenu(R.menu.menu_admin);
            showFragment(new AdminUsersFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment next = fragmentForMenuId(item.getItemId());
            if (next != null) {
                showFragment(next);
                return true;
            }
            return false;
        });
    }

    private Fragment fragmentForMenuId(int id) {
        if (id == R.id.nav_student_profile) return new StudentProfileFragment();
        if (id == R.id.nav_student_courses) return new StudentCoursesFragment();
        if (id == R.id.nav_student_grades) return new StudentGradesFragment();
        if (id == R.id.nav_student_attendance) return new StudentAttendanceFragment();
        if (id == R.id.nav_student_notices) return new NoticesFragment();

        if (id == R.id.nav_teacher_courses) return new TeacherCoursesFragment();
        if (id == R.id.nav_teacher_grades) return new TeacherGradesFragment();
        if (id == R.id.nav_teacher_attendance) return new TeacherAttendanceFragment();
        if (id == R.id.nav_teacher_students) return new TeacherStudentsFragment();
        if (id == R.id.nav_teacher_notices) return new NoticesFragment();

        if (id == R.id.nav_admin_users) return new AdminUsersFragment();
        if (id == R.id.nav_admin_courses) return new AdminCoursesFragment();
        if (id == R.id.nav_admin_notices) return new AdminNoticesFragment();
        if (id == R.id.nav_admin_stats) return new AdminStatsFragment();
        return null;
    }

    private void showFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
