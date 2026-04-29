package com.jade.repository;

import com.jade.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    Page<Post> findByUserIdOrderByCreateTimeDesc(Long userId, Pageable pageable);
    Page<Post> findByStatusOrderByCreateTimeDesc(Post.PostStatus status, Pageable pageable);
    
    @Query("SELECT p FROM Post p ORDER BY p.likeCount DESC, p.createTime DESC")
    Page<Post> findTopPosts(Pageable pageable);
    
    @Query("SELECT p FROM Post p WHERE p.user.id = :userId ORDER BY p.createTime DESC")
    List<Post> findByUserId(Long userId);
    
    Page<Post> findByMerchantIdOrderByCreateTimeDesc(Long merchantId, Pageable pageable);
    
    long countByMerchantIdAndType(Long merchantId, Post.PostType type);
    
    long countByMerchantIdAndStatus(Long merchantId, Post.PostStatus status);
    
    @Transactional
    void deleteByMerchantId(Long merchantId);
}