package com.example.boardapi.service;

import com.example.boardapi.dto.CommentRequest;
import com.example.boardapi.dto.CommentResponse;
import com.example.boardapi.dto.LikeResponse;
import com.example.boardapi.entity.Comment;
import com.example.boardapi.entity.Like;
import com.example.boardapi.entity.LikeTargetType;
import com.example.boardapi.repository.CommentRepository;
import com.example.boardapi.exception.ApiException;
import com.example.boardapi.entity.Post;
import com.example.boardapi.repository.LikeRepository;
import com.example.boardapi.repository.PostRepository;
import com.example.boardapi.entity.User;
import com.example.boardapi.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final LikeRepository likeRepository;

    public CommentService(
            CommentRepository commentRepository,
            PostRepository postRepository,
            UserRepository userRepository,
            LikeRepository likeRepository
    ) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.likeRepository = likeRepository;
    }

    @Transactional
    public CommentResponse create(Long postId, CommentRequest request, Authentication authentication) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Post not found."));
        User author = getCurrentUser(authentication);
        return CommentResponse.of(commentRepository.save(new Comment(post, author, request.content())), 0, false);
    }

    @Transactional
    public CommentResponse update(Long commentId, CommentRequest request, Authentication authentication) {
        Comment comment = getComment(commentId);
        requireAuthor(comment, authentication);
        comment.update(request.content());
        Long currentUserId = getCurrentUser(authentication).getId();
        return CommentResponse.of(
                comment,
                likeCount(commentId),
                likedByUser(commentId, currentUserId)
        );
    }

    @Transactional
    public void delete(Long commentId, Authentication authentication) {
        Comment comment = getComment(commentId);
        requireAuthor(comment, authentication);
        likeRepository.deleteByTargetTypeAndTargetId(LikeTargetType.COMMENT, commentId);
        commentRepository.delete(comment);
    }

    @Transactional
    public LikeResponse toggleLike(Long commentId, Authentication authentication) {
        Comment comment = getComment(commentId);
        User user = getCurrentUser(authentication);
        return likeRepository.findByTargetTypeAndTargetIdAndUserId(LikeTargetType.COMMENT, commentId, user.getId())
                .map(like -> {
                    likeRepository.delete(like);
                    return new LikeResponse(false, likeCount(commentId));
                })
                .orElseGet(() -> {
                    likeRepository.save(Like.forComment(comment.getId(), user));
                    return new LikeResponse(true, likeCount(commentId));
                });
    }

    private Comment getComment(Long commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Comment not found."));
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid authentication."));
    }

    private long likeCount(Long commentId) {
        return likeRepository.countByTargetTypeAndTargetId(LikeTargetType.COMMENT, commentId);
    }

    private boolean likedByUser(Long commentId, Long userId) {
        return likeRepository.existsByTargetTypeAndTargetIdAndUserId(LikeTargetType.COMMENT, commentId, userId);
    }

    private void requireAuthor(Comment comment, Authentication authentication) {
        if (!comment.getAuthor().getUsername().equals(authentication.getName())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only the author can update or delete this comment.");
        }
    }
}
