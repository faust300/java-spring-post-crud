package com.example.boardapi.controller;

import com.example.boardapi.dto.CommentRequest;
import com.example.boardapi.dto.CommentResponse;
import com.example.boardapi.service.CommentService;
import com.example.boardapi.dto.LikeResponse;
import com.example.boardapi.dto.PostDetailResponse;
import com.example.boardapi.dto.PostRequest;
import com.example.boardapi.dto.PostSummaryResponse;
import com.example.boardapi.service.PostService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/posts")
public class PostController {
    private final PostService postService;
    private final CommentService commentService;

    public PostController(PostService postService, CommentService commentService) {
        this.postService = postService;
        this.commentService = commentService;
    }

    @GetMapping
    public Page<PostSummaryResponse> findPosts(@PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return postService.findPosts(pageable);
    }

    @GetMapping("/{postId}")
    public PostDetailResponse findPost(@PathVariable Long postId, Authentication authentication) {
        return postService.findPost(postId, authentication);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostSummaryResponse create(@Valid @RequestBody PostRequest request, Authentication authentication) {
        return postService.create(request, authentication);
    }

    @PutMapping("/{postId}")
    public PostSummaryResponse update(
            @PathVariable Long postId,
            @Valid @RequestBody PostRequest request,
            Authentication authentication
    ) {
        return postService.update(postId, request, authentication);
    }

    @DeleteMapping("/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long postId, Authentication authentication) {
        postService.delete(postId, authentication);
    }

    @PatchMapping("/{postId}/like")
    public LikeResponse toggleLike(@PathVariable Long postId, Authentication authentication) {
        return postService.toggleLike(postId, authentication);
    }

    @PatchMapping("/comments/{commentId}/like")
    public LikeResponse toggleCommentLike(@PathVariable Long commentId, Authentication authentication) {
        return commentService.toggleLike(commentId, authentication);
    }

    @PostMapping("/{postId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse createComment(
            @PathVariable Long postId,
            @Valid @RequestBody CommentRequest request,
            Authentication authentication
    ) {
        return commentService.create(postId, request, authentication);
    }

    @PutMapping("/comments/{commentId}")
    public CommentResponse updateComment(
            @PathVariable Long commentId,
            @Valid @RequestBody CommentRequest request,
            Authentication authentication
    ) {
        return commentService.update(commentId, request, authentication);
    }

    @DeleteMapping("/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@PathVariable Long commentId, Authentication authentication) {
        commentService.delete(commentId, authentication);
    }
}
