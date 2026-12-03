package com.chjcfcaloc2020.lostfound.post.repository;

import com.chjcfcaloc2020.lostfound.post.entity.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;
import java.util.UUID;

public final class PostSpecifications {

    private PostSpecifications() {
    }

    public static Specification<Post> hasType(PostType type) {
        return (root, query, cb) ->
                type == null ? null : cb.equal(root.get("type"), type);
    }

    public static Specification<Post> hasCategory(ItemCategory category) {
        return (root, query, cb) ->
                category == null ? null :
                        cb.equal(root.get("category"), category);
    }

    public static Specification<Post> isActive() {
        return (root, query, cb) ->
                cb.equal(root.get("status"), PostStatus.ACTIVE);
    }

    public static Specification<Post> keywordContains(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) {
                return null;
            }

            String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";

            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern),
                    cb.like(cb.lower(root.get("locationText")), pattern)
            );
        };
    }

    public static Specification<Post> hasOwner(UUID userId) {
        return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
    }

    public static Specification<Post> isNotDeleted() {
        return (root, query, cb) -> cb.notEqual(root.get("status"), PostStatus.DELETED);
    }
}