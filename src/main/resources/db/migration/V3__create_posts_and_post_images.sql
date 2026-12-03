CREATE TABLE posts
(
    id            UUID PRIMARY KEY,
    user_id       UUID NOT NULL,
    type          VARCHAR(20) NOT NULL,
    status        VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    category      VARCHAR(30) NOT NULL,

    title         VARCHAR(150) NOT NULL,
    description   TEXT NOT NULL,
    color         VARCHAR(50),
    brand         VARCHAR(100),

    location_text VARCHAR(255) NOT NULL,
    latitude      NUMERIC(10, 7),
    longitude     NUMERIC(10, 7),

    event_time    TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at    TIMESTAMP WITH TIME ZONE,

    attributes    JSONB,
    hidden_details JSONB,

    created_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version       BIGINT NOT NULL DEFAULT 0,

    CONSTRAINT fk_posts_user
        FOREIGN KEY (user_id) REFERENCES app_users(id),

    CONSTRAINT chk_posts_type
        CHECK (type IN ('LOST', 'FOUND')),

    CONSTRAINT chk_posts_status
        CHECK (status IN ('ACTIVE', 'RESOLVED', 'CLOSED', 'EXPIRED', 'DELETED')),

    CONSTRAINT chk_posts_latitude
        CHECK (latitude IS NULL OR latitude BETWEEN -90 AND 90),

    CONSTRAINT chk_posts_longitude
        CHECK (longitude IS NULL OR longitude BETWEEN -180 AND 180),

    CONSTRAINT chk_posts_expiration
        CHECK (expires_at IS NULL OR expires_at > event_time)
);

CREATE INDEX idx_posts_user_id ON posts(user_id);
CREATE INDEX idx_posts_type_status ON posts(type, status);
CREATE INDEX idx_posts_category ON posts(category);
CREATE INDEX idx_posts_created_at ON posts(created_at DESC);


CREATE TABLE post_images
(
    id                UUID PRIMARY KEY,
    post_id           UUID NOT NULL,
    storage_key       VARCHAR(500) NOT NULL UNIQUE,
    content_type      VARCHAR(100) NOT NULL,
    size_bytes        BIGINT NOT NULL,
    moderation_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_post_images_post
        FOREIGN KEY (post_id) REFERENCES posts(id),

    CONSTRAINT chk_post_images_moderation
        CHECK (moderation_status IN ('PENDING', 'APPROVED', 'REJECTED')),

    CONSTRAINT chk_post_images_size
        CHECK (size_bytes > 0)
);

CREATE INDEX idx_post_images_post_id ON post_images(post_id);