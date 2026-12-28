package com.example.bulletinboard.data.model;

public class User {
    public final long id;
    public final String login;
    public final String fullName;
    public final String role;

    public User(long id, String login, String fullName, String role) {
        this.id = id;
        this.login = login;
        this.fullName = fullName;
        this.role = role;
    }

    public boolean isAdmin() {
        return "admin".equals(role);
    }
}
