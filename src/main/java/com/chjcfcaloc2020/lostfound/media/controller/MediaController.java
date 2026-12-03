package com.chjcfcaloc2020.lostfound.media.controller;

import com.chjcfcaloc2020.lostfound.common.security.CurrentUser;
import com.chjcfcaloc2020.lostfound.media.dto.MediaResponse;
import com.chjcfcaloc2020.lostfound.media.service.MediaService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/posts/{postId}/images")
@SecurityRequirement(name = "bearerAuth")
public class MediaController {

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MediaResponse upload(
            @PathVariable UUID postId,
            @AuthenticationPrincipal Jwt jwt,
            @RequestPart("file")MultipartFile file
    ) {
        return mediaService.upload(postId, CurrentUser.id(jwt), file);
    }

    @DeleteMapping("/{imageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable UUID postId,
            @PathVariable UUID imageId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        mediaService.delete(postId, imageId, CurrentUser.id(jwt));
    }
}