package com.chjcfcaloc2020.lostfound.post.service;

import com.chjcfcaloc2020.lostfound.common.exception.InvalidPostException;
import com.chjcfcaloc2020.lostfound.common.exception.PostNotEditableException;
import com.chjcfcaloc2020.lostfound.common.exception.PostNotFoundException;
import com.chjcfcaloc2020.lostfound.media.dto.MediaResponse;
import com.chjcfcaloc2020.lostfound.media.service.MediaService;
import com.chjcfcaloc2020.lostfound.post.dto.CreatePostRequest;
import com.chjcfcaloc2020.lostfound.post.dto.PostResponse;
import com.chjcfcaloc2020.lostfound.post.dto.UpdatePostRequest;
import com.chjcfcaloc2020.lostfound.post.entity.ItemCategory;
import com.chjcfcaloc2020.lostfound.post.entity.Post;
import com.chjcfcaloc2020.lostfound.post.entity.PostStatus;
import com.chjcfcaloc2020.lostfound.post.entity.PostType;
import com.chjcfcaloc2020.lostfound.post.event.PostDeletedEvent;
import com.chjcfcaloc2020.lostfound.post.repository.PostRepository;
import com.chjcfcaloc2020.lostfound.post.repository.PostSpecifications;
import com.chjcfcaloc2020.lostfound.user.entity.User;
import com.chjcfcaloc2020.lostfound.user.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PostService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final Duration DEFAULT_TTL = Duration.ofDays(90);
    private static final Duration MAX_TTL = Duration.ofDays(180);
    private static final Duration CLOCK_SKEW = Duration.ofMinutes(5);

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostAccessService postAccessService;
    private final MediaService mediaService;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    public PostService(PostRepository postRepository, UserRepository userRepository, PostAccessService postAccessService,
                       MediaService mediaService, ApplicationEventPublisher events, Clock clock) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.postAccessService = postAccessService;
        this.mediaService = mediaService;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public PostResponse create(UUID userId, CreatePostRequest request) {
        User user = userRepository.findById(userId).filter(User::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy người dùng"));

        Instant now = Instant.now(clock);
        validateEventTime(request.eventTime(), now);
        Instant expiresAt = resolveExpiry(request.eventTime(), request.expiresAt(), null, now);

        Post post = new Post(
                user,
                request.type(),
                request.category(),
                request.title().trim(),
                request.description().trim(),
                blankToNull(request.color()),
                blankToNull(request.brand()),
                request.locationText().trim(),
                request.latitude(),
                request.longitude(),
                request.eventTime(),
                expiresAt,
                toHiddenDetails(request.hiddenDetails())
        );

        return PostResponse.from(postRepository.save(post), userId, List.of());
    }

    @Transactional(readOnly = true)
    public Page<PostResponse> findAll(UUID currentUserId, PostType postType, ItemCategory itemCategory,
                                      String keyword, Pageable pageable) {
        Specification<Post> specification = Specification.allOf(
                PostSpecifications.isActive(),
                PostSpecifications.hasType(postType),
                PostSpecifications.hasCategory(itemCategory),
                PostSpecifications.keywordContains(keyword)
        );

        Page<Post> page = postRepository.findAll(specification, safePageable(pageable));
        Map<UUID, List<MediaResponse>> images = mediaService.getImagesForPosts(
                page.getContent().stream().map(Post::getId).toList());

        return page.map(post -> PostResponse.from(
                post, currentUserId, images.getOrDefault(post.getId(), List.of())
        ));
    }

    @Transactional(readOnly = true)
    public PostResponse findById(UUID postId, UUID currentUserId) {
        Instant now = Instant.now(clock);

        Post post = postRepository.findById(postId)
                .filter(p -> canView(p, currentUserId, now))
                .orElseThrow(PostNotFoundException::new);

        return PostResponse.from(post, currentUserId, mediaService.getImagesForPost(postId));
    }

    /** Chi tiết xác minh: chỉ chủ bài được xem. */
    @Transactional(readOnly = true)
    public Map<String, Object> getHiddenDetails(UUID postId, UUID userId) {
        Map<String, Object> details = postAccessService.getOwnedPost(postId, userId).getHiddenDetails();
        return details == null ? Map.of() : details;
    }

    @Transactional
    public PostResponse update(UUID postId, UUID userId, UpdatePostRequest request) {
        Post post = postAccessService.getOwnedPost(postId, userId);

        // chặn ghi đè bản cũ
        if (!post.getVersion().equals(request.version())) {
            throw new ObjectOptimisticLockingFailureException(Post.class, postId);
        }
        if (post.getStatus() != PostStatus.ACTIVE) {
            throw new PostNotEditableException();
        }

        Instant now = Instant.now(clock);
        validateEventTime(request.eventTime(), now);
        Instant expiresAt = resolveExpiry(
                request.eventTime(), request.expiresAt(), post.getExpiresAt(), now);

        // null = giữ nguyên; map rỗng = xóa hết
        Map<String, Object> hiddenDetails = request.hiddenDetails() == null
                ? post.getHiddenDetails()
                : toHiddenDetails(request.hiddenDetails());

        post.update(
                request.category(),
                request.title().trim(),
                request.description().trim(),
                blankToNull(request.color()),
                blankToNull(request.brand()),
                request.locationText().trim(),
                request.latitude(),
                request.longitude(),
                request.eventTime(),
                expiresAt,
                hiddenDetails
        );

        return PostResponse.from(post, userId, mediaService.getImagesForPost(postId));
    }

    @Transactional
    public void delete(UUID postId, UUID userId) {
        Post post = postAccessService.getOwnedPost(postId, userId);
        post.markDeleted();
        events.publishEvent(new PostDeletedEvent(postId));   // listener chạy sau khi commit
    }

    @Transactional(readOnly = true)
    public Page<PostResponse> findMine(UUID userId, Pageable pageable) {
        Specification<Post> specification = Specification.allOf(
                PostSpecifications.hasOwner(userId),
                PostSpecifications.isNotDeleted());

        Page<Post> page = postRepository.findAll(specification, safePageable(pageable));

        Map<UUID, List<MediaResponse>> images = mediaService.getImagesForPosts(
                page.getContent().stream().map(Post::getId).toList());

        return page.map(post -> PostResponse.from(
                post, userId, images.getOrDefault(post.getId(), List.of())));
    }

    // ---------- helpers ----------

    private boolean canView(Post post, UUID currentUserId, Instant now) {
        if (post.getStatus() == PostStatus.DELETED) {
            return false;
        }
        boolean owner = post.getUser().getId().equals(currentUserId);
        boolean publiclyVisible = post.getStatus() == PostStatus.ACTIVE
                && (post.getExpiresAt() == null || post.getExpiresAt().isAfter(now));
        return owner || publiclyVisible;
    }

    private void validateEventTime(Instant eventTime, Instant now) {
        if (eventTime.isAfter(now.plus(CLOCK_SKEW))) {
            throw new InvalidPostException("Thời điểm mất/tìm thấy không được ở tương lai");
        }
    }

    private Instant resolveExpiry(Instant eventTime, Instant requested, Instant fallback, Instant now) {
        Instant expiresAt;
        if (requested != null) {
            if (!requested.isAfter(now)) {
                throw new InvalidPostException("Thời gian hết hạn phải ở tương lai");
            }
            if (requested.isAfter(now.plus(MAX_TTL))) {
                throw new InvalidPostException("Thời gian hết hạn tối đa là " + MAX_TTL.toDays() + " ngày");
            }
            expiresAt = requested;
        } else {
            expiresAt = fallback != null ? fallback : now.plus(DEFAULT_TTL);
        }
        if (!expiresAt.isAfter(eventTime)) {
            throw new InvalidPostException("Thời gian hết hạn phải sau thời điểm mất/tìm thấy");
        }
        return expiresAt;
    }

    private static Pageable safePageable(Pageable pageable) {
        return PageRequest.of(
                Math.max(pageable.getPageNumber(), 0),
                Math.min(Math.max(pageable.getPageSize(), 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
    }

    private static Map<String, Object> toHiddenDetails(Map<String, String> source) {
        return source == null ? null : new LinkedHashMap<>(source);
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
