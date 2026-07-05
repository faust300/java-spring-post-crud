package com.example.boardapi.service;

import com.example.boardapi.dto.CommentResponse;
import com.example.boardapi.repository.CommentRepository;
import com.example.boardapi.exception.ApiException;
import com.example.boardapi.dto.LikeResponse;
import com.example.boardapi.entity.Like;
import com.example.boardapi.entity.LikeTargetType;
import com.example.boardapi.repository.LikeRepository;
import com.example.boardapi.dto.PostDetailResponse;
import com.example.boardapi.dto.PostRequest;
import com.example.boardapi.dto.PostSummaryResponse;
import com.example.boardapi.entity.Post;
import com.example.boardapi.repository.PostRepository;
import com.example.boardapi.entity.User;
import com.example.boardapi.repository.UserRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final LikeRepository likeRepository;

    public PostService(
            PostRepository postRepository,
            UserRepository userRepository,
            CommentRepository commentRepository,
            LikeRepository likeRepository
    ) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
        this.likeRepository = likeRepository;
    }

    @Transactional(readOnly = true)
    public Page<PostSummaryResponse> findPosts(Pageable pageable) {
        return postRepository.findAll(pageable)
                .map(post -> PostSummaryResponse.of(post, likeCount(LikeTargetType.POST, post.getId())));
    }

    @Transactional
    public PostDetailResponse findPost(Long postId, Authentication authentication) {
        Post post = getPost(postId);
        post.increaseViewCount();
        Long currentUserId = getCurrentUserIdOrNull(authentication);
        List<CommentResponse> comments = commentRepository.findByPostIdOrderByCreatedAtAsc(postId)
                .stream()
                .map(comment -> CommentResponse.of(
                        comment,
                        likeCount(LikeTargetType.COMMENT, comment.getId()),
                        currentUserId != null && likedByUser(LikeTargetType.COMMENT, comment.getId(), currentUserId)
                ))
                .toList();
        return new PostDetailResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getAuthor().getUsername(),
                post.getViewCount(),
                likeCount(LikeTargetType.POST, postId),
                currentUserId != null && likedByUser(LikeTargetType.POST, postId, currentUserId),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                comments
        );
    }

    @Transactional
    public PostSummaryResponse create(PostRequest request, Authentication authentication) {
        User author = getCurrentUser(authentication);
        Post post = postRepository.save(new Post(request.title(), request.content(), author));
        return PostSummaryResponse.of(post, 0);
    }

    @Transactional
    public PostSummaryResponse update(Long postId, PostRequest request, Authentication authentication) {
        Post post = getPost(postId);
        requireAuthor(post, authentication);
        post.update(request.title(), request.content());
        return PostSummaryResponse.of(post, likeCount(LikeTargetType.POST, postId));
    }

    @Transactional
    public void delete(Long postId, Authentication authentication) {
        Post post = getPost(postId);
        requireAuthor(post, authentication);
        likeRepository.deleteByTargetTypeAndTargetId(LikeTargetType.POST, postId);
        commentRepository.findIdsByPostId(postId)
                .forEach(commentId -> likeRepository.deleteByTargetTypeAndTargetId(LikeTargetType.COMMENT, commentId));
        commentRepository.deleteByPostId(postId);
        postRepository.delete(post);
    }

    @Transactional
    public LikeResponse toggleLike(Long postId, Authentication authentication) {
        Post post = getPost(postId);
        User user = getCurrentUser(authentication);
        return likeRepository.findByTargetTypeAndTargetIdAndUserId(LikeTargetType.POST, postId, user.getId())
                .map(like -> {
                    likeRepository.delete(like);
                    return new LikeResponse(false, likeCount(LikeTargetType.POST, postId));
                })
                .orElseGet(() -> {
                    likeRepository.save(Like.forPost(post.getId(), user));
                    return new LikeResponse(true, likeCount(LikeTargetType.POST, postId));
                });
    }

    private Post getPost(Long postId) {
        return postRepository.findById(postId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Post not found."));
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid authentication."));
    }

    private Long getCurrentUserIdOrNull(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        return userRepository.findByUsername(authentication.getName()).map(User::getId).orElse(null);
    }

    private long likeCount(LikeTargetType targetType, Long targetId) {
        return likeRepository.countByTargetTypeAndTargetId(targetType, targetId);
    }

    private boolean likedByUser(LikeTargetType targetType, Long targetId, Long userId) {
        return likeRepository.existsByTargetTypeAndTargetIdAndUserId(targetType, targetId, userId);
    }

    private void requireAuthor(Post post, Authentication authentication) {
        if (!post.getAuthor().getUsername().equals(authentication.getName())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the author can update or delete this post.");
        }
    }
}
