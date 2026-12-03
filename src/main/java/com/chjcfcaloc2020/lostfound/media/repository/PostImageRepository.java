package com.chjcfcaloc2020.lostfound.media.repository;

import com.chjcfcaloc2020.lostfound.media.entity.PostImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PostImageRepository extends JpaRepository<PostImage, UUID> {

    List<PostImage> findAllByPostIdOrderByCreatedAtAsc(UUID postId);
    List<PostImage> findAllByPostIdInOrderByCreatedAtAsc(Collection<UUID> postIds);
    Optional<PostImage> findByIdAndPostId(UUID id, UUID postId);
    long countByPostId(UUID postId);

    @Modifying
    @Query("delete from PostImage i where i.post.id = :postId")
    void deleteAllByPostId(@Param("postId") UUID postId);
}
