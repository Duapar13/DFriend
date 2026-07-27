package com.duapar.dfriend.model;

import java.util.UUID;

public class FriendRequest {

    private final UUID fromId;
    private final String fromName;
    private final long expiresAt;

    public FriendRequest(UUID fromId, String fromName, long expiresAt) {
        this.fromId = fromId;
        this.fromName = fromName;
        this.expiresAt = expiresAt;
    }

    public UUID getFromId() {
        return fromId;
    }

    public String getFromName() {
        return fromName;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiresAt;
    }
}
