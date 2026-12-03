package com.chjcfcaloc2020.lostfound.post.controller;

import com.chjcfcaloc2020.lostfound.common.security.CurrentUser;
import com.chjcfcaloc2020.lostfound.common.web.PageResponse;
import com.chjcfcaloc2020.lostfound.post.dto.CreatePostRequest;
import com.chjcfcaloc2020.lostfound.post.dto.PostResponse;
import com.chjcfcaloc2020.lostfound.post.dto.UpdatePostRequest;
import com.chjcfcaloc2020.lostfound.post.entity.ItemCategory;
import com.chjcfcaloc2020.lostfound.post.entity.PostType;
import com.chjcfcaloc2020.lostfound.post.service.PostService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/posts")
@SecurityRequirement(name = "bearerAuth")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public ResponseEntity<PostResponse> create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreatePostRequest request
    ) {
        PostResponse created = postService.create(CurrentUser.id(jwt), request);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public PageResponse<PostResponse> findAll(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) PostType type,
            @RequestParam(required = false) ItemCategory category,
            @RequestParam(required = false) @Size(max = 100, message = "Từ khóa tối đa 100 ký tự") String keyword,
            @PageableDefault(size = 20) Pageable pageable   // sort của client bị bỏ qua, service tự đặt thứ tự
    ) {
        return PageResponse.from(
                postService.findAll(CurrentUser.id(jwt), type, category, keyword, pageable));
    }

    @GetMapping("/mine")
    public PageResponse<PostResponse> findMine(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return PageResponse.from(postService.findMine(CurrentUser.id(jwt), pageable));
    }

    @GetMapping("/{id}")
    public PostResponse findById(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return postService.findById(id, CurrentUser.id(jwt));
    }

    /** Chi tiết xác minh: chỉ chủ bài; tuyệt đối không cho cache. */
    @GetMapping("/{id}/hidden-details")
    public ResponseEntity<Map<String, Object>> getHiddenDetails(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(postService.getHiddenDetails(id, CurrentUser.id(jwt)));
    }

    @PutMapping("/{id}")
    public PostResponse update(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UpdatePostRequest request
    ) {
        return postService.update(id, CurrentUser.id(jwt), request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        postService.delete(id, CurrentUser.id(jwt));
    }
}
