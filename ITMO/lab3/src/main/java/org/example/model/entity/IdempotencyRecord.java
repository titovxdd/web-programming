package org.example.model.entity;

import java.time.Instant;

public class IdempotencyRecord {
    private Long id;
    private User user;
    private String idempotencyKey;
    private String requestHash;
    private Instant createdAt;
    private String batchId;

    public IdempotencyRecord() {
    }

    public IdempotencyRecord(User user, String idempotencyKey, String requestHash, String batchId) {
        this.user = user;
        this.idempotencyKey = idempotencyKey;
        this.requestHash = requestHash;
        this.batchId = batchId;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getRequestHash() { return requestHash; }
    public String getBatchId() { return batchId; }
    public Instant getCreatedAt() { return createdAt; }
}
