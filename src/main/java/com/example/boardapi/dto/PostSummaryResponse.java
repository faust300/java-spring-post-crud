package com.example.boardapi.dto;

import com.example.boardapi.entity.Post;
import java.time.LocalDateTime;

public record PostSummaryResponse(
        Long id,
        String title,
        String author,
        long viewCount,
        long likeCount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static PostSummaryResponse of(Post post, long likeCount) {
        return new PostSummaryResponse(
                post.getId(),
                post.getTitle(),
                post.getAuthor().getUsername(),
                post.getViewCount(),
                likeCount,
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}
