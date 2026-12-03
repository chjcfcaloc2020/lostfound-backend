package com.chjcfcaloc2020.lostfound.media.service;

import com.chjcfcaloc2020.lostfound.common.exception.InvalidImageException;
import com.chjcfcaloc2020.lostfound.common.exception.MediaNotFoundException;
import com.chjcfcaloc2020.lostfound.common.exception.StorageUnavailableException;
import com.chjcfcaloc2020.lostfound.media.config.StorageProperties;
import com.chjcfcaloc2020.lostfound.media.dto.MediaResponse;
import com.chjcfcaloc2020.lostfound.media.entity.PostImage;
import com.chjcfcaloc2020.lostfound.media.repository.PostImageRepository;
import com.chjcfcaloc2020.lostfound.post.entity.Post;
import com.chjcfcaloc2020.lostfound.post.service.PostAccessService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.ObjectIdentifier;
import software.amazon.awssdk.services.s3.model.DeleteObjectsResponse;
import software.amazon.awssdk.services.s3.model.DeleteObjectsRequest;
import software.amazon.awssdk.services.s3.model.Delete;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.Collection;
import java.util.stream.Collectors;

@Service
public class MediaService {

    private static final Logger log = LoggerFactory.getLogger(MediaService.class);
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;
    private static final int MAX_IMAGES_PER_POST = 5;

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final PostImageRepository imageRepository;
    private final PostAccessService postAccessService;
    private final TransactionTemplate transactionTemplate;
    private final ImageSanitizer imageSanitizer;
    private final StorageProperties properties;

    public MediaService(S3Client s3Client, S3Presigner s3Presigner, PostImageRepository imageRepository,
                        PostAccessService postAccessService, TransactionTemplate transactionTemplate,
                        ImageSanitizer imageSanitizer, StorageProperties properties) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
        this.imageRepository = imageRepository;
        this.postAccessService = postAccessService;
        this.transactionTemplate = transactionTemplate;
        this.imageSanitizer = imageSanitizer;
        this.properties = properties;
    }

    public MediaResponse upload(UUID postId, UUID userId, MultipartFile file) {
        postAccessService.assertOwned(postId, userId);

        if (file == null || file.isEmpty()) {
            throw new InvalidImageException("File ảnh không được để trống");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidImageException("Dung lượng ảnh tối đa là 5 MB");
        }
        if (imageRepository.countByPostId(postId) >= MAX_IMAGES_PER_POST) {
            throw new InvalidImageException("Mỗi tin tối đa " + MAX_IMAGES_PER_POST + " ảnh");
        }

        byte[] original;
        try {
            original = file.getBytes();
        } catch (IOException ex) {
            throw new InvalidImageException("Không thể đọc file ảnh");
        }

        ImageSanitizer.SanitizedImage image = imageSanitizer.sanitize(original);
        String storageKey = "posts/" + postId + "/" + UUID.randomUUID() + "." + image.extension();

        try {
            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(properties.bucket())
                            .key(storageKey)
                            .contentType(image.contentType())
                            .contentLength((long) image.bytes().length)
                            .build(),
                    RequestBody.fromBytes(image.bytes())
            );
        } catch (SdkException ex) {
            log.error("Không thể ghi object lên storage: {}", storageKey, ex);
            throw new StorageUnavailableException(ex);
        }

        try {
            PostImage saved = transactionTemplate.execute(status -> {
               // kiểm tra lại quyền ngay trong transaction (tin có thể vừa bị xóa)
                Post post = postAccessService.getOwnedPost(postId, userId);
                return imageRepository.save(new PostImage(post, storageKey, image.contentType(), image.bytes().length));
            });
            return toResponse(Objects.requireNonNull(saved));
        } catch (RuntimeException ex) {
            deleteObjectQuietly(storageKey);
            throw ex;
        }
    }

    public List<MediaResponse> getImagesForPost(UUID postId) {
        return imageRepository
                .findAllByPostIdOrderByCreatedAtAsc(postId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Map<UUID, List<MediaResponse>> getImagesForPosts(Collection<UUID> postIds) {
        if (postIds.isEmpty()) {
            return Map.of();
        }
        return imageRepository.findAllByPostIdInOrderByCreatedAtAsc(postIds).stream()
                .collect(Collectors.groupingBy(
                        image -> image.getPost().getId(),
                        Collectors.mapping(this::toResponse, Collectors.toList())));
    }

    public void delete(UUID postId, UUID imageId, UUID userId) {
        postAccessService.assertOwned(postId, userId);

        // tìm và xóa metadata trong cùng một transaction
        String storageKey = transactionTemplate.execute(status -> {
           PostImage image = imageRepository.findByIdAndPostId(imageId, postId)
                   .orElseThrow(MediaNotFoundException::new);
           imageRepository.delete(image);
           return image.getStorageKey();
        });

        deleteObjectQuietly(Objects.requireNonNull(storageKey));
    }

    /**
     * Xóa toàn bộ ảnh của một tin: metadata trong DB, sau đó mọi object dưới prefix của tin.
     * Idempotent: gọi lại nhiều lần vẫn an toàn.
     */
    public void deleteAllForPost(UUID postId) {
        Objects.requireNonNull(postId, "postId");

        transactionTemplate.executeWithoutResult(status ->
                imageRepository.deleteAllByPostId(postId));

        // prefix luôn có dạng posts/<uuid>/ nên không bao giờ khớp nhầm tin khác
        deleteObjectsWithPrefix("posts/" + postId + "/");
    }

    private void deleteObjectsWithPrefix(String prefix) {
        try {
            String continuationToken = null;
            do {
                ListObjectsV2Response listing = s3Client.listObjectsV2(
                        ListObjectsV2Request.builder()
                                .bucket(properties.bucket())
                                .prefix(prefix)
                                .continuationToken(continuationToken)
                                .build());

                if (!listing.contents().isEmpty()) {
                    List<ObjectIdentifier> ids = listing.contents().stream()
                            .map(o -> ObjectIdentifier.builder().key(o.key()).build())
                            .toList();

                    DeleteObjectsResponse response = s3Client.deleteObjects(
                            DeleteObjectsRequest.builder()
                                    .bucket(properties.bucket())
                                    .delete(Delete.builder().objects(ids).quiet(true).build())
                                    .build());

                    if (response.hasErrors() && !response.errors().isEmpty()) {
                        log.error("Một số object không xóa được dưới prefix {}: {}",
                                prefix, response.errors());
                    }
                }

                continuationToken = Boolean.TRUE.equals(listing.isTruncated())
                        ? listing.nextContinuationToken()
                        : null;
            } while (continuationToken != null);
        } catch (SdkException e) {
            // đây là việc dọn dẹp chạy nền: ghi log, không ném ra ngoài
            log.error("Không thể xóa object dưới prefix {}", prefix, e);
        }
    }

    private void deleteObjectQuietly(String storageKey) {
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(properties.bucket())
                    .key(storageKey)
                    .build());
        } catch (RuntimeException ex) {
            log.error("Không thể xóa object khỏi storage: {}", storageKey, ex);
        }
    }

    private MediaResponse toResponse(PostImage image) {
        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(properties.presignedUrlTtl())
                .getObjectRequest(r -> r.bucket(properties.bucket()).key(image.getStorageKey()))
                .build();

        String url = s3Presigner.presignGetObject(presignRequest).url().toString();

        return new MediaResponse(
                image.getId(),
                url,
                image.getContentType(),
                image.getSizeBytes(),
                image.getModerationStatus(),
                image.getCreatedAt()
        );
    }
}
