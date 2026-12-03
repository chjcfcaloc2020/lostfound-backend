package com.chjcfcaloc2020.lostfound.post.entity;

public enum PostStatus {
    ACTIVE,
    RESOLVED,
    CLOSED,
    EXPIRED,
    DELETED;

    public boolean isTerminal() {
        return this == CLOSED || this == EXPIRED || this == DELETED;
    }
}
