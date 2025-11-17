package com.seg2505.uTaste.models;

import java.util.regex.Pattern;

public class User {

    public enum Role {
        ADMIN,
        CHEF,
        WAITER
    }

    private String username;
    private String password;
    private Role role;

    public User(String username, String password, Role role) {
        if (!isUsernameValid(username)) {
            throw new IllegalArgumentException("Username must be between 3 and 20 alphanumeric characters.");
        }
        if (!isPasswordValid(password)) {
            throw new IllegalArgumentException("Password must be at least 8 characters long and contain a number.");
        }
        if (role == null) {
            throw new IllegalArgumentException("User role cannot be null.");
        }
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    public void setUsername(String username) {
        if (!isUsernameValid(username)) {
            throw new IllegalArgumentException("Username must be between 3 and 20 alphanumeric characters.");
        }
        this.username = username;
    }

    public void setPassword(String password) {
        if (!isPasswordValid(password)) {
            throw new IllegalArgumentException("Password must be at least 8 characters long and contain a number.");
        }
        this.password = password;
    }

    public static boolean isUsernameValid(String username) {
        return username != null && username.matches("^[a-zA-Z0-9]{3,20}$");
    }

    public static boolean isPasswordValid(String password) {
        return password != null && password.length() >= 8 && Pattern.compile(".*\\d.*").matcher(password).matches();
    }

    public boolean checkPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }
}
