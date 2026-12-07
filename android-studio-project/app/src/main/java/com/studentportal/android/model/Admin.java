package com.studentportal.android.model;

public class Admin extends User {
    public Admin() {
        super();
        setRole(Role.ADMIN);
    }

    public Admin(String username, String password, String fullName, String email, String phone) {
        super(username, password, fullName, email, phone, Role.ADMIN);
    }
}
