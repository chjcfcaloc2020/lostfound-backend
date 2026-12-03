package com.chjcfcaloc2020.lostfound.media.dto;

import com.chjcfcaloc2020.lostfound.media.entity.ModerationStatus;

import java.time.Instant;
import java.util.UUID;

public record MediaResponse(
        UUID id,
        String url,
        String contentType,
        long sizeBytes,
        ModerationStatus moderationStatus,
        Instant createdAt
) {
}