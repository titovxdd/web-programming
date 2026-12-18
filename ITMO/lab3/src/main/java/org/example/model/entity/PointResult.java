package org.example.model.entity;

import java.time.Instant;

public class PointResult {
    private Long id;
    private double x;
    private double y;
    private int r;
    private boolean hit;
    private AreaVersion areaVersion;
    private User user;
    private Instant createdAt;
    private String batchId;

    public PointResult() {}
    public PointResult(double x, double y, int r, boolean hit, User user, AreaVersion areaVersion, String batchId) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.user = user;
        this.areaVersion = areaVersion;
        this.createdAt = Instant.now();
        this.batchId = batchId;
    }

    public Long getId() { return id; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getR() { return r; }
    public boolean isHit() { return hit; }
    public User getUser() { return user; }
    public AreaVersion getAreaVersion() { return areaVersion; }
    public Instant getCreatedAt() { return createdAt; }
    public String getBatchId() {return batchId;}
}
