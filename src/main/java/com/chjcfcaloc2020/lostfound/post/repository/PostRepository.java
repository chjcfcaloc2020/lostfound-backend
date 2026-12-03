package com.chjcfcaloc2020.lostfound.post.repository;

import com.chjcfcaloc2020.lostfound.post.entity.Post;
import com.chjcfcaloc2020.lostfound.post.entity.PostStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface PostRepository extends JpaRepository<Post, UUID>, JpaSpecificationExecutor<Post> {

    boolean existsByIdAndUser_IdAndStatusNot(UUID id, UUID userId, PostStatus status);

    @Override
    @EntityGraph(attributePaths = "user")
    Page<Post> findAll(Specification<Post> spec, Pageable pageable);
}
