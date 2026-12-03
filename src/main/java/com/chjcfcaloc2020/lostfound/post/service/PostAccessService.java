package com.chjcfcaloc2020.lostfound.post.service;

import com.chjcfcaloc2020.lostfound.common.exception.PostNotFoundException;
import com.chjcfcaloc2020.lostfound.post.entity.Post;
import com.chjcfcaloc2020.lostfound.post.entity.PostStatus;
import com.chjcfcaloc2020.lostfound.post.repository.PostRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class PostAccessService {

    private final PostRepository postRepository;

    public PostAccessService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Transactional(readOnly = true)
    public Post getOwnedPost(UUID postId, UUID userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bài đăng"));

        if (!post.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bài đăng");
        }

        if (post.getStatus() == PostStatus.DELETED) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bài đăng");
        }

        return post;
    }

    @Transactional(readOnly = true)
    public void assertOwned(UUID postId, UUID userId) {
        if (!postRepository.existsByIdAndUser_IdAndStatusNot(postId, userId, PostStatus.DELETED)) {
            throw new PostNotFoundException();
        }
    }
}
