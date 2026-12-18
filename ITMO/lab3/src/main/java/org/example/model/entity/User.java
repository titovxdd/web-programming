package org.example.model.entity;

import java.time.Instant;
import java.util.ArrayList;

public class User {
    private Long id;
    private String username;
    private String passwordHash;
    private Role role;
    private Instant createdAt;
    private ArrayList<PointResult> results = new ArrayList<>();


    public User() {
    }

    public User(String username, String passwordHash, Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = java.time.Instant.now();
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public java.time.Instant getCreatedAt() { return createdAt; }
    public ArrayList<PointResult> getResults() { return results; }

    public enum Role {
        USER, ADMIN
    }

}
