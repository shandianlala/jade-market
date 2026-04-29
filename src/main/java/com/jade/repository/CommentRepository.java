package com.jade.repository;

import com.jade.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    Page<Comment> findByPostIdOrderByCreateTimeDesc(Long postId, Pageable pageable);
    Page<Comment> findByUserIdOrderByCreateTimeDesc(Long userId, Pageable pageable);
    List<Comment> findByParentId(Long parentId);
    
    @Query("SELECT c FROM Comment c WHERE c.post.id = :postId AND c.parent IS NULL ORDER BY c.createTime DESC")
    Page<Comment> findTopLevelCommentsByPostId(Long postId, Pageable pageable);
    
    @Query("SELECT c FROM Comment c WHERE c.post.user.id = :userId ORDER BY c.createTime DESC")
    Page<Comment> findCommentsOnUserPosts(Long userId, Pageable pageable);

    Page<Comment> findByTargetUserIdOrderByCreateTimeDesc(Long userId, Pageable pageable);

    @Query("SELECT c FROM Comment c WHERE c.post.id = :postId ORDER BY c.createTime ASC")
    List<Comment> findByPostIdOrderByCreateTimeAsc(Long postId);

    long countByPostId(Long postId);
    
    long countByTargetUserId(Long targetUserId);
    
    long countByTargetUserIdAndCreateTimeAfter(Long targetUserId, LocalDateTime createTime);
}