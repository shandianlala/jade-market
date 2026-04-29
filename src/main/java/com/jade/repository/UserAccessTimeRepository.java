package com.jade.repository;

import com.jade.entity.UserAccessTime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserAccessTimeRepository extends JpaRepository<UserAccessTime, Long> {
    
    Optional<UserAccessTime> findByUserId(Long userId);
    
    @Modifying
    @Query("UPDATE UserAccessTime u SET u.commentReceivedViewTime = :time WHERE u.userId = :userId")
    void updateCommentReceivedViewTime(@Param("userId") Long userId, @Param("time") LocalDateTime time);
    
    @Modifying
    @Query("UPDATE UserAccessTime u SET u.likeReceivedViewTime = :time WHERE u.userId = :userId")
    void updateLikeReceivedViewTime(@Param("userId") Long userId, @Param("time") LocalDateTime time);
}