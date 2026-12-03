package com.chjcfcaloc2020.lostfound.post.dto;

import com.chjcfcaloc2020.lostfound.media.dto.MediaResponse;
import com.chjcfcaloc2020.lostfound.post.entity.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PostResponse(
        UUID id,
        String ownerName,
        boolean ownedByCurrentUser,
        PostType type,
        PostStatus status,
        ItemCategory category,
        String title,
        String description,
        String color,
        String brand,
        String locationText,
        BigDecimal latitude,
        BigDecimal longitude,
        Instant eventTime,
        Instant expiresAt,
        Instant createdAt,
        Instant updatedAt,
        Long version,
        List<MediaResponse> images
) {
    public static PostResponse from(Post post, UUID currentUserId, List<MediaResponse> images) {
        return new PostResponse(
                post.getId(),
                post.getUser().getFullName(),
                post.getUser().getId().equals(currentUserId),
                post.getType(),
                post.getStatus(),
                post.getCategory(),
                post.getTitle(),
                post.getDescription(),
                post.getColor(),
                post.getBrand(),
                post.getLocationText(),
                post.getLatitude(),
                post.getLongitude(),
                post.getEventTime(),
                post.getExpiresAt(),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                post.getVersion(),
                images == null ? List.of() : List.copyOf(images)
        );
    }
}