package com.chjcfcaloc2020.lostfound.media.config;

import com.chjcfcaloc2020.lostfound.media.service.MediaService;
import com.chjcfcaloc2020.lostfound.post.event.PostDeletedEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
class PostDeletedListener {
    private final MediaService mediaService;

    PostDeletedListener(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void onPostDeleted(PostDeletedEvent event) {
        mediaService.deleteAllForPost(event.postId());   // cần viết: xóa metadata và object
    }
}