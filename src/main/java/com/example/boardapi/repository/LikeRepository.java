package com.example.boardapi.repository;

import com.example.boardapi.entity.Like;
import com.example.boardapi.entity.LikeTargetType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LikeRepository extends JpaRepository<Like, Long> {
    Optional<Like> findByTargetTypeAndTargetIdAndUserId(LikeTargetType targetType, Long targetId, Long userId);

    long countByTargetTypeAndTargetId(LikeTargetType targetType, Long targetId);

    boolean existsByTargetTypeAndTargetIdAndUserId(LikeTargetType targetType, Long targetId, Long userId);

    void deleteByTargetTypeAndTargetId(LikeTargetType targetType, Long targetId);
}
