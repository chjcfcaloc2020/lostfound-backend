package com.chjcfcaloc2020.lostfound.post.entity;

import com.chjcfcaloc2020.lostfound.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, updatable = false)
    private PostType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PostStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ItemCategory category;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(length = 50)
    private String color;

    @Column(length = 100)
    private String brand;

    @Column(name = "location_text", nullable = false)
    private String locationText;

    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "event_time", nullable = false)
    private Instant eventTime;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> attributes;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "hidden_details", columnDefinition = "jsonb")
    private Map<String, Object> hiddenDetails;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    public Post(
            User user,
            PostType type,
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
            Map<String, Object> hiddenDetails
    ) {
        this.user = user;
        this.type = type;
        this.category = category;
        this.title = title;
        this.description = description;
        this.color = color;
        this.brand = brand;
        this.locationText = locationText;
        this.latitude = latitude;
        this.longitude = longitude;
        this.eventTime = eventTime;
        this.expiresAt = expiresAt;
        this.hiddenDetails = hiddenDetails;
        this.status = PostStatus.ACTIVE;
    }

    public void update(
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
            Map<String, Object> hiddenDetails
    ) {
        if (status.isTerminal()) {
            throw new IllegalStateException("Không thể sửa tin ở trạng thái " + status);
        }
        this.category = category;
        this.title = title;
        this.description = description;
        this.color = color;
        this.brand = brand;
        this.locationText = locationText;
        this.latitude = latitude;
        this.longitude = longitude;
        this.eventTime = eventTime;
        this.expiresAt = expiresAt;
        this.hiddenDetails = hiddenDetails;
    }

    public void changeStatus(PostStatus newStatus) {
        this.status = newStatus;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void markDeleted() {
        this.status = PostStatus.DELETED;
    }
}