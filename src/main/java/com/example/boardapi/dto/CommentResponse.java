package com.example.boardapi.dto;

import com.example.boardapi.entity.Comment;
import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        String content,
        String author,
        long likeCount,
        boolean likedByMe,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CommentResponse of(Comment comment, long likeCount, boolean likedByMe) {
        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getAuthor().getUsername(),
                likeCount,
                likedByMe,
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }
}
