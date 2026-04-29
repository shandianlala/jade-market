package com.jade.repository;

import com.jade.entity.Like;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {

    Page<Like> findByUserIdAndStatusOrderByCreateTimeDesc(Long userId, Like.LikeStatus status, Pageable pageable);

    Page<Like> findByTargetUserIdAndStatusOrderByCreateTimeDesc(Long targetUserId, Like.LikeStatus status, Pageable pageable);

    Optional<Like> findByUserIdAndTargetIdAndType(Long userId, Long targetId, Like.LikeType type);
    
    boolean existsByUserIdAndTargetIdAndTypeAndStatus(Long userId, Long targetId, Like.LikeType type, Like.LikeStatus status);
    
    long countByTargetIdAndTypeAndStatus(Long targetId, Like.LikeType type, Like.LikeStatus status);
    
    @Query("SELECT COUNT(l) FROM Like l WHERE l.targetId = :targetId AND l.type = :type AND l.status = 'LIKE'")
    long countLikesByTargetIdAndType(@Param("targetId") Long targetId, @Param("type") Like.LikeType type);
    
    long countByTargetUserIdAndStatus(Long targetUserId, Like.LikeStatus status);
    
    long countByTargetUserIdAndStatusAndCreateTimeAfter(Long targetUserId, Like.LikeStatus status, LocalDateTime createTime);
}