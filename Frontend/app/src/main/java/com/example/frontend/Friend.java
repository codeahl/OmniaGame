package com.example.frontend;

public class Friend {
    private String username;
    private int userId;

    public Friend(String username, int userId) {
        this.username = username;
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public int getUserId() {
        return userId;
    }

    public void setUsername(String username) {
        this.username = username;
    }
} 